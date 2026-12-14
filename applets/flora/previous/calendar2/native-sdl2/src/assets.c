#include "assets.h"

#include <limits.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>

#if defined(_WIN32)
#include <windows.h>
#include <direct.h>
#elif defined(__APPLE__)
#include <mach-o/dyld.h>
#include <unistd.h>
#elif defined(__linux__)
#include <unistd.h>
#endif

#ifndef PATH_MAX
#if defined(_WIN32)
#define PATH_MAX MAX_PATH
#else
#define PATH_MAX 4096
#endif
#endif

#ifndef S_ISDIR
#define S_ISDIR(mode) (((mode) & S_IFMT) == S_IFDIR)
#endif

static int directory_exists(const char *path) {
    struct stat st;
    return stat(path, &st) == 0 && S_ISDIR(st.st_mode);
}

static char *find_last_path_separator(char *path) {
    char *slash = strrchr(path, '/');
    char *backslash = strrchr(path, '\\');
    if (slash == NULL) {
        return backslash;
    }
    if (backslash == NULL) {
        return slash;
    }
    return slash > backslash ? slash : backslash;
}

static int resolve_full_path(char *buffer, size_t buffer_size) {
#if defined(_WIN32)
    return _fullpath(buffer, buffer, buffer_size) != NULL ? 0 : -1;
#else
    char resolved[PATH_MAX];
    if (realpath(buffer, resolved) == NULL) {
        return -1;
    }

    size_t resolved_length = strlen(resolved);
    if (resolved_length + 1 > buffer_size) {
        return -1;
    }

    memcpy(buffer, resolved, resolved_length + 1);
    return 0;
#endif
}

static int resolve_executable_dir(char *buffer, size_t buffer_size) {
#if defined(_WIN32)
    DWORD size = GetModuleFileNameA(NULL, buffer, (DWORD)buffer_size);
    if (size == 0 || size >= buffer_size) {
        return -1;
    }
#elif defined(__APPLE__)
    uint32_t size = (uint32_t)buffer_size;
    if (_NSGetExecutablePath(buffer, &size) != 0) {
        return -1;
    }
#elif defined(__linux__)
    ssize_t size = readlink("/proc/self/exe", buffer, buffer_size - 1);
    if (size < 0) {
        return -1;
    }
    buffer[size] = '\0';
#else
    (void)buffer;
    (void)buffer_size;
    return -1;
#endif

    if (resolve_full_path(buffer, buffer_size) != 0) {
        return -1;
    }

    char *last_separator = find_last_path_separator(buffer);
    if (last_separator == NULL) {
        return -1;
    }

    *last_separator = '\0';
    return 0;
}

static const char *resolve_asset_dir(char *buffer, size_t buffer_size) {
    const char *env_dir = getenv("MAEDA_ASSET_DIR");
    if (env_dir != NULL && *env_dir != '\0') {
        return env_dir;
    }

    char executable_dir[PATH_MAX];
    if (resolve_executable_dir(executable_dir, sizeof(executable_dir)) == 0) {
#if defined(__APPLE__)
        if (snprintf(buffer, buffer_size, "%s/../Resources/assets", executable_dir) < (int)buffer_size &&
            directory_exists(buffer)) {
            return buffer;
        }
#endif
        if (snprintf(buffer, buffer_size, "%s/assets", executable_dir) < (int)buffer_size &&
            directory_exists(buffer)) {
            return buffer;
        }
    }

    return NATIVE_SDL2_ASSET_DIR;
}

static int asset_load(BitmapAsset *asset, const char *root_dir, const char *filename) {
    char path[1024];
    snprintf(path, sizeof(path), "%s/ims/%s", root_dir, filename);

    SDL_Surface *loaded = SDL_LoadBMP(path);
    if (loaded == NULL) {
        fprintf(stderr, "Failed to load asset %s: %s\n", path, SDL_GetError());
        return -1;
    }

    SDL_Surface *converted = SDL_ConvertSurfaceFormat(loaded, SDL_PIXELFORMAT_ARGB8888, 0);
    SDL_FreeSurface(loaded);
    if (converted == NULL) {
        fprintf(stderr, "Failed to convert asset %s: %s\n", path, SDL_GetError());
        return -1;
    }

    asset->surface = converted;
    asset->use_color_key = true;
    if (SDL_MUSTLOCK(converted) && SDL_LockSurface(converted) == 0) {
        asset->color_key = *(uint32_t *)converted->pixels;
        SDL_UnlockSurface(converted);
    } else {
        asset->color_key = *(uint32_t *)converted->pixels;
    }
    return 0;
}

static void asset_destroy(BitmapAsset *asset) {
    if (asset->surface != NULL) {
        SDL_FreeSurface(asset->surface);
        asset->surface = NULL;
    }
    asset->color_key = 0;
    asset->use_color_key = false;
}

int assets_load(AssetSet *assets) {
    memset(assets, 0, sizeof(*assets));
    char asset_dir[PATH_MAX];
    const char *root_dir = resolve_asset_dir(asset_dir, sizeof(asset_dir));

    if (asset_load(&assets->shiseido, root_dir, "shiseido.bmp") != 0 ||
        asset_load(&assets->maeda2, root_dir, "maeda2.bmp") != 0) {
        assets_destroy(assets);
        return -1;
    }

    for (int i = 0; i < 10; ++i) {
        char red_name[32];
        char blue_name[32];
        snprintf(red_name, sizeof(red_name), "r%d.bmp", i);
        snprintf(blue_name, sizeof(blue_name), "b%d.bmp", i);

        if (asset_load(&assets->red_digits[i], root_dir, red_name) != 0 ||
            asset_load(&assets->blue_digits[i], root_dir, blue_name) != 0) {
            assets_destroy(assets);
            return -1;
        }
    }

    return 0;
}

void assets_destroy(AssetSet *assets) {
    asset_destroy(&assets->shiseido);
    asset_destroy(&assets->maeda2);

    for (int i = 0; i < 10; ++i) {
        asset_destroy(&assets->red_digits[i]);
        asset_destroy(&assets->blue_digits[i]);
    }
}

const BitmapAsset *assets_red_digit(const AssetSet *assets, int digit) {
    return &assets->red_digits[digit];
}

const BitmapAsset *assets_blue_digit(const AssetSet *assets, int digit) {
    return &assets->blue_digits[digit];
}

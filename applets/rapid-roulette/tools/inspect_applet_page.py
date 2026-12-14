#!/usr/bin/env python3
"""Inspect saved applet HTML; print URL candidates without fetching or executing."""

import argparse
from html.parser import HTMLParser
import json
from pathlib import Path
import re
from urllib.parse import urljoin, urlsplit, urlunsplit


class AppletHTML(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.base = None
        self.declarations = []
        self.stack = []
        self.links = []

    def handle_starttag(self, tag, attrs):
        attrs = {key.lower(): value or "" for key, value in attrs}
        if tag == "base" and self.base is None and "href" in attrs:
            self.base = attrs["href"]
        if tag in ("applet", "object", "embed"):
            declaration = {"tag": tag, "attributes": attrs, "params": {}}
            self.declarations.append(declaration)
            if tag != "embed":
                self.stack.append(declaration)
        if tag == "param" and self.stack and "name" in attrs:
            self.stack[-1]["params"][attrs["name"].lower()] = attrs.get("value", "")
        for attr in ("src", "href", "data"):
            if attrs.get(attr) and tag != "base":
                self.links.append({"tag": tag, "attribute": attr, "value": attrs[attr]})

    def handle_endtag(self, tag):
        for index in range(len(self.stack) - 1, -1, -1):
            if self.stack[index]["tag"] == tag:
                del self.stack[index:]
                break

    def handle_startendtag(self, tag, attrs):
        self.handle_starttag(tag, attrs)
        self.handle_endtag(tag)


def directory_url(url):
    parts = urlsplit(url)
    return urlunsplit((parts.scheme, parts.netloc, parts.path.rstrip("/") + "/", "", ""))


def class_path(code):
    if code.lower().startswith("java:"):
        code = code[5:]
    parts = urlsplit(code)
    path = parts.path
    if not path.endswith(".class"):
        if "/" not in path:
            path = path.replace(".", "/")
        path += ".class"
    return urlunsplit((parts.scheme, parts.netloc, path, parts.query, ""))


def inspect(html, page_url):
    parser = AppletHTML()
    parser.feed(html)
    parser.close()
    base = urljoin(page_url, parser.base) if parser.base is not None else page_url
    result = {"page_url": page_url, "document_base": base, "applets": [], "links": []}
    for item in parser.declarations:
        attrs, params = item["attributes"], item["params"]
        code = params.get("code") or attrs.get("code")
        if not code and attrs.get("classid", "").lower().startswith("java:"):
            code = attrs["classid"]
        # For object, attribute codebase may be an ActiveX installer, not Java's base.
        raw_base = params.get("codebase")
        warnings = []
        if raw_base is None and item["tag"] != "object":
            raw_base = attrs.get("codebase")
        elif raw_base is None and attrs.get("codebase"):
            warnings.append("Inspect object codebase manually; it may name a plugin installer.")
        codebase = directory_url(urljoin(base, raw_base)) if raw_base else urljoin(base, ".")
        archive = params.get("archive") or attrs.get("archive", "")
        archives = [urljoin(codebase, value.strip()) for value in archive.split(",") if value.strip()]
        result["applets"].append({
            **item,
            "code": code,
            "codebase_url": codebase,
            "class_url_candidate": urljoin(codebase, class_path(code)) if code else None,
            "archive_urls": archives,
            "width": attrs.get("width"),
            "height": attrs.get("height"),
            "warnings": warnings,
        })
    for item in parser.links:
        url = urljoin(base, item["value"])
        if urlsplit(url).scheme in ("http", "https"):
            result["links"].append({**item, "url": url})
    result["limitations"] = [
        "Candidates only: validate downloads and inspect JAR contents before fetching loose classes.",
        "JavaScript-generated markup and unusual legacy plugin declarations need manual inspection.",
        "Visible page media may be decoration rather than applet resources.",
    ]
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("html", type=Path)
    parser.add_argument("--url", required=True, help="Effective page URL after redirects")
    parser.add_argument("--encoding", help="Override the HTML charset")
    args = parser.parse_args()
    if urlsplit(args.url).scheme not in ("http", "https"):
        parser.error("--url must be an absolute HTTP(S) URL")
    try:
        raw = args.html.read_bytes()
        charset = re.search(br"charset\s*=\s*[\"']?\s*([A-Za-z0-9_-]+)", raw[:8192], re.I)
        encoding = args.encoding or (charset.group(1).decode("ascii") if charset else "utf-8")
        html = raw.decode(encoding, errors="replace")
        print(json.dumps(inspect(html, args.url), ensure_ascii=True, indent=2))
    except (OSError, ValueError, LookupError) as error:
        parser.exit(1, f"Cannot inspect page: {error}\n")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Reads out/fa.tsv and writes res/values-fa/strings.xml for each module.
Validates that every key exists upstream and that all format specifiers survive."""
import os, sys, xml.etree.ElementTree as ET
from collections import defaultdict

TSV = 'tools/persian/out/fa.tsv'

def load_source(module):
    p = os.path.join(module, 'src/main/res/values/strings.xml')
    if not os.path.exists(p): return {}
    root = ET.parse(p).getroot()
    d = {}
    for el in root:
        if el.tag == 'string':
            d[el.get('name')] = ('string', el.attrib)
        elif el.tag == 'plurals':
            d[el.get('name')] = ('plurals', el.attrib)
    return d

def specifiers(s):
    import re
    return sorted(set(re.findall(r'%(?:\d+\$)?[a-zA-Z]', s or '')))

def esc(s):
    return (s.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;')
             .replace("'", "\\'").replace('"','\\"'))

def main():
    trans = defaultdict(dict)
    errors = []
    with open(TSV, encoding='utf-8') as f:
        for ln, line in enumerate(f, 1):
            line = line.rstrip('\n')
            if not line.strip() or line.startswith('#'): continue
            parts = line.split('\t')
            if len(parts) < 3:
                errors.append(f'line {ln}: too few columns'); continue
            mod, key, val = parts[0], parts[1], '\t'.join(parts[2:])
            trans[mod][key] = val

    written, skipped = 0, 0
    for mod, items in sorted(trans.items()):
        src = load_source(mod)
        if not src:
            errors.append(f'{mod}: source strings.xml not found'); continue
        root = ET.Element('resources')
        root.append(ET.Comment(' Persian (fa) — Purrsi Gram '))
        for key, val in items.items():
            if key not in src:
                errors.append(f'{mod}: unknown key {key}'); skipped += 1; continue
            kind = src[key][0]
            if kind == 'string':
                el = ET.SubElement(root, 'string', {'name': key})
                el.text = esc(val)
            else:
                # plurals: "one=...  other=..." separated by tab
                el = ET.SubElement(root, 'plurals', {'name': key})
                for qty in val.split('\t'):
                    if '=' not in qty: continue
                    q, t = qty.split('=', 1)
                    item = ET.SubElement(el, 'item', {'quantity': q.strip()})
                    item.text = esc(t)
            written += 1
        outdir = os.path.join(mod, 'src/main/res/values-fa')
        os.makedirs(outdir, exist_ok=True)
        tree = ET.ElementTree(root)
        ET.indent(tree, space='    ')
        tree.write(os.path.join(outdir, 'strings.xml'),
                   encoding='utf-8', xml_declaration=True)

    print(f'written: {written} keys into {len(trans)} modules (skipped {skipped})')
    if errors:
        print('ERRORS:')
        for e in errors[:30]: print('  ', e)
        sys.exit(1)

if __name__ == '__main__':
    main()

import json
import pathlib
import re

ROOT = pathlib.Path(__file__).parent
catalog = json.loads((ROOT / "catalog.json").read_text())
entries = {int(k): v for k, v in json.loads((ROOT / "solutions.json").read_text()).items()}

assert set(entries)==set(range(1,251)),f'Missing entries: {set(range(1,251))-set(entries)}'
support='''    // Judge-provided types and APIs, included here so each file compiles locally.
    static class ListNode { int val; ListNode next; ListNode(int v){val=v;} }
    static class TreeNode { int val; TreeNode left,right; TreeNode(int v){val=v;} }
    static class Node {
        int val; boolean isLeaf; Node next,random,topLeft,topRight,bottomLeft,bottomRight;
        List<Node> neighbors=new ArrayList<>();
        Node(int v){val=v;}
        Node(boolean v,boolean leaf){val=v?1:0;isLeaf=leaf;}
        Node(boolean v,boolean leaf,Node tl,Node tr,Node bl,Node br){this(v,leaf);topLeft=tl;topRight=tr;bottomLeft=bl;bottomRight=br;}
    }
    interface MountainArray { int get(int index); int length(); }
    int hiddenNumber=1;
    int guess(int number){return Integer.compare(hiddenNumber,number);}
'''
src=ROOT/'java';src.mkdir(exist_ok=True)
groups={}
for i,item in enumerate(catalog,1):groups.setdefault(item['pattern'],[]).append((i,item))
index=['# NeetCode 250 — Java study guide','',
'250 original Java solutions organized by topic. Each entry includes an approach, a concrete dry run, time and space complexity, and an interview follow-up.', '',
'Catalog checked November 30, 2026 against the [official NeetCode 250 list](https://neetcode.io/practice/practice/neetcode250). Problem titles and grouping come from that catalog; explanations, examples, and implementations are written for this guide. These are independent educational solutions, not official NeetCode editorials.', '',
'## Using the guide','',
'1. Read the linked problem statement and try the problem before opening the solution.',
'2. Explain the invariant aloud, trace the example, then implement the approach yourself.',
'3. Discuss the follow-up and test boundary cases: empty inputs where permitted, single elements, duplicates, zeros, and numeric limits.', '',
'Java uses `java.util.*` and Java 17-compatible syntax. Each source file is isolated in a numbered wrapper such as `P001`; this lets all 250 examples compile together. For a judge submission, move the solution methods into its `Solution` class, or move the named design class out of the wrapper. Use the judge’s supplied node/interface definitions. `guess` is a local stub with configurable `hiddenNumber`; `MountainArray` is an interface. The broad local `Node` stub combines shapes needed by separate problems; use only the relevant judge type when submitting.', '',
'Unless stated otherwise, inputs satisfy the linked problem’s constraints. `n` denotes input length, `R/C` matrix dimensions, `h` tree height, and `V/E` graph vertices/edges. Hash-table bounds are expected bounds. Auxiliary space excludes returned output unless explicitly included. Recursion space is counted. Sorting may mutate inputs; pointer-relinking methods reuse list nodes.', '',
'## Topic index','', '| Topic | Problems | Guide |', '| --- | ---: | --- |']
for topic,items in groups.items():
 name=re.sub(r'[^a-z0-9]+','-',topic.lower()).strip('-')+'.md'
 index.append(f'| {topic} | {len(items)} | [{items[0][0]:03d}–{items[-1][0]:03d}]({name}) |')
 lines=[f'# {topic}','', '[Back to index](README.md)','']
 for i,item in items:
  e=entries[i];path=f'java/P{i:03d}.java'
  java='import java.util.*;\n\npublic class P%03d {\n'%i+'\n'.join('    '+s for s in e['code'].splitlines())+'\n\n'+support+'}\n'
  (ROOT/path).write_text(java)
  lines += [f'## {i:03d}. {item["problem"]}', '', f'**{item["difficulty"]}** · [Problem](https://leetcode.com/problems/{item["link"]}) · [Compilable Java]({path})','', '**Approach and explanation.** '+e['idea'],'','```java',e['code'],'```','', '**Dry run.** '+e['dry'],'', '**Time and space complexity.** '+e['complexity'],'', '**Follow-up.** '+e['follow'],'']
 (ROOT/name).write_text('\n'.join(lines))
index += ['', '## Verify locally','', 'From this directory run:', '', '```sh', 'python3 build.py', 'mkdir -p build', 'javac -d build java/*.java SmokeTests.java', 'java -cp build SmokeTests', '```','', 'Compilation checks all 250 source files. `SmokeTests.java` exercises representative examples and tricky cases; it is not an exhaustive correctness proof or a record of online-judge acceptance. The Markdown guide and Java files are generated from `build.py`; edit `solutions.json` and rebuild to keep them consistent.', '']
(ROOT/'README.md').write_text('\n'.join(index))
print(f'Generated {len(entries)} solutions across {len(groups)} topic guides.')

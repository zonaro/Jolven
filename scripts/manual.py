"""Run python3 scripts/manual.py from repository root with Pandoc 3."""
from pathlib import Path
import subprocess, re, hashlib
source = Path('README.md').read_text()
body = source[source.index('## Instalação'):]
body = re.sub(r'\]\((?!https?://|#)', '](https://github.com/zonaro/Jolven/blob/master/', body)
html = subprocess.check_output(['pandoc','-f','gfm','-t','html5','--wrap=none','--no-highlight'],input=body,text=True)
sections = re.split(r'<h2 id="([^"]+)">(.+?)</h2>',html)
chapters = list(zip(sections[1::3], sections[2::3], sections[3::3]))
assert len(chapters) == body.count('\n## ') + 1
toc = ''.join(f'<a href="#{key}">{title}</a>' for key,title,_ in chapters)
content = ''.join(f'<section id="{key}"><h2>{title}</h2>{text}<a href="#top">↑ Índice</a></section>' for key,title,text in chapters)
template = Path('scripts/manual.template.html').read_text()
digest = hashlib.sha256((source+template+Path(__file__).read_text()).encode()).hexdigest()
target = Path('lemuroid-app/src/main/assets/manual.html')
target.write_text(f'<!-- {digest} -->\n'+template.replace('@toc@',toc).replace('@content@',content))

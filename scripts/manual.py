"""Check the shared Android and Pages manual without generating a second copy."""
from html.parser import HTMLParser
from pathlib import Path


class Guide(HTMLParser):
    def __init__(self):
        super().__init__()
        self.ids = set()
        self.links = set()
        self.chapters = []
        self.index = []
        self.nav = False

    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if 'id' in a:
            assert a['id'] not in self.ids, a['id']
            self.ids.add(a['id'])
        if tag == 'section' and a.get('class') == 'level2':
            self.chapters.append(a['id'])
        if tag == 'nav':
            self.nav = True
        if tag == 'a' and a.get('href', '').startswith('#'):
            self.links.add(a['href'][1:])
            if self.nav:
                self.index.append(a['href'][1:])

    def handle_endtag(self, tag):
        if tag == 'nav':
            self.nav = False


guide = Guide()
guide.feed(Path('site/guia/index.html').read_text())
assert guide.chapters and guide.chapters == guide.index, (guide.chapters, guide.index)
assert not guide.links - guide.ids, guide.links - guide.ids
assert 'site/guia' in Path('lemuroid-app/build.gradle.kts').read_text()
print(len(guide.chapters), 'chapters verified')

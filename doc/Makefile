MMD := $(wildcard diagrams/*.mmd)
PDF := $(MMD:.mmd=.pdf)

all: main.pdf

diagrams/%.pdf: diagrams/%.mmd
	npx -y @mermaid-js/mermaid-cli -i $< -o $@

main.pdf: main.tex $(wildcard sections/*.tex) $(PDF) $(wildcard wireframes/*.png)
	tectonic main.tex

diagrams: $(PDF)

clean:
	rm -f main.pdf diagrams/*.pdf

.PHONY: all diagrams clean

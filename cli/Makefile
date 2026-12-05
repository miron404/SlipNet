.PHONY: build windows resolvers clean

VERSION ?= dev
LDFLAGS := -s -w -X main.version=$(VERSION)

build: resolvers
	CGO_ENABLED=0 go build -trimpath -ldflags='$(LDFLAGS)' -o slipnet .

windows: resolvers
	GOOS=windows GOARCH=amd64 CGO_ENABLED=0 go build -trimpath -ldflags='$(LDFLAGS)' -o slipnet.exe .

resolvers:
	cp ../app/src/main/res/raw/resolvers.txt resolvers.txt

clean:
	rm -f slipnet slipnet.exe resolvers.txt

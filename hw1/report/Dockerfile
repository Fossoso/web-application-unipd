# basic compilation environment
FROM ubuntu:22.04

# avoid interactions during package installation
ENV DEBIAN_FRONTEND=noninteractive

# run commands during the build phase
RUN apt-get update && apt-get install -y --no-install-recommends \
  # common latex packages
  texlive-latex-extra \
  # standard latex fonts
  texlive-fonts-recommended \
  # additional fonts
  texlive-fonts-extra \
  # automated document compilation
  latexmk \
  # cleaning operations
  && apt-get clean \
  && rm -rf /var/lib/apt/lists/*

# set the working directory in the container
WORKDIR /doc

# main command (always executed). Docker-Compose arguments will be appended to this
ENTRYPOINT ["latexmk"]

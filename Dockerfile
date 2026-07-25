# syntax=docker/dockerfile:1
FROM eclipse-temurin:17-jdk

LABEL description="Thaumcraft 4.2.3.5 to Minecraft 1.20.1 development environment"

ENV DEBIAN_FRONTEND=noninteractive
ENV LC_ALL=C.UTF-8
ENV LANG=C.UTF-8

RUN set -eux; \
    apt-get update; \
    apt-get install -y --no-install-recommends \
        bash \
        ca-certificates \
        curl \
        git \
        jq \
        python3 \
        ripgrep \
        unzip; \
    apt-get clean; \
    rm -rf /var/lib/apt/lists/*

RUN groupadd --gid 1024 thaum \
    && useradd --uid 1024 --gid thaum --create-home --shell /bin/bash thaum

WORKDIR /workspace/thaumcraft
USER thaum
ENTRYPOINT ["/bin/bash"]

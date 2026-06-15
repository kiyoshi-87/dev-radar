FROM ubuntu:latest
LABEL authors="ayans"

ENTRYPOINT ["top", "-b"]
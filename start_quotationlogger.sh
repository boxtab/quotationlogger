#!/bin/sh

docker run \
    --detach \
    --rm \
    --volume ${PWD}:/home \
    --workdir /home \
    --interactive \
    --tty \
    --name quotationlogger \
    openjdk:17 java -jar ./out/artifacts/QuotationLogger_jar/QuotationLogger.jar

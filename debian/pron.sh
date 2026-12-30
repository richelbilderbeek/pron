#!/bin/sh
folder=/usr/share/pron
exec java -cp "${folder}/pron.jar:${folder}/core.jar" pron "$@"

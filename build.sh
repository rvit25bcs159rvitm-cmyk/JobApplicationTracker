#!/usr/bin/env bash
set -e

mkdir -p lib out

curl -fsSL https://repo.maven.apache.org/maven2/org/postgresql/postgresql/42.7.8/postgresql-42.7.8.jar -o lib/postgresql.jar

javac -cp lib/postgresql.jar -d out src/*.java

echo "Build completed successfully!"
#!/usr/bin/env bash
DEFAULT_JVM_OPTS=("-Xmx64m" "-Xms64m")
APP_BASE_NAME=$(basename "$0")
CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar
JAVACMD="java"
JVM_OPTS=("${DEFAULT_JVM_OPTS[@]}")
if [ -n "$JAVA_OPTS" ]; then JVM_OPTS+=($JAVA_OPTS); fi
if [ -n "$GRADLE_OPTS" ]; then JVM_OPTS+=($GRADLE_OPTS); fi
JVM_OPTS+=("-Dorg.gradle.appname=$APP_BASE_NAME")
exec "$JAVACMD" "${JVM_OPTS[@]}" -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
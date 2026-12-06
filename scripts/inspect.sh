#!/usr/bin/env sh
set -eu
JAR="${1:-../original/visualclient-1.5.0.jar}"
echo '=== JAR contents ==='
jar tf "$JAR"
echo '\n=== Mod metadata ==='
unzip -p "$JAR" fabric.mod.json
for CLASS in \
  dev.visual.client.fx.Fx \
  dev.visual.client.fx.FxRender \
  'dev.visual.client.fx.FxRender$Cam' \
  dev.visual.client.fx.Models \
  dev.visual.client.gui.ClickGuiScreen \
  dev.visual.client.Config \
  dev.visual.client.module.ModuleManager; do
  echo "\n=== $CLASS ==="
  javap -classpath "$JAR" -p -c "$CLASS"
done

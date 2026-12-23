#!/bin/sh
#
# Copyright (C) 2026 QuickQuestion contributors
#
# This program is free software; you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation; either version 2 of the License, or
# (at your option) any later version.
#
# This program is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with this program; if not, write to the Free Software
# Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301,
# USA.
#

#
# for reference and future work this is how to launch with flatpak
#
exec flatpak run \
  --unshare=ipc \
  --nosocket=wayland \
  --nosocket=session-bus \
  --filesystem=/tmp/.X11-unix \
  org.chromium.Chromium \
  --display=:5 \
  --user-data-dir="/tmp/chromium-disp5" \
  --ozone-platform=x11 \
  --disable-gpu \
  --no-first-run \
  --no-default-browser-check \
  --window-size=601,801 --window-position=0,0 \
  "$@"

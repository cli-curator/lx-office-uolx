# 构建说明 / Build Guide

## 前置条件 / Prerequisites
JDK、Android SDK（platform android-33 与 build-tools）、apktool。  
JDK, Android SDK (platform android-33 and build-tools), and apktool.

## 构建命令 / Build command
```bash
export ANDROID_HOME=/path/to/android-sdk
cd app
./build-lx-apk.sh
```

## 签名 / Signing
签名密钥不随仓库发布。用自己的密钥：设置 `KEYSTORE`、`KEY_ALIAS`、`KEYSTORE_PASSWORD`、`KEY_PASSWORD` 环境变量；不设置则生成未签名包。  
Signing keys are not published with this repository. Use your own key via `KEYSTORE`, `KEY_ALIAS`, `KEYSTORE_PASSWORD`, and `KEY_PASSWORD`; without them an unsigned APK is produced.

## 格式样品 / Format samples
```bash
cd format/samples
python3 generate_samples.py
python3 ../parser/uolx_parse.py sample.uolx
```

## 目录说明 / Directory notes
`app/src` 是软件源码，`format/src` 是格式核心副本，`app/decoded` 是清单资源资产。历史备份、构建产物与签名材料不进仓库。  
`app/src` is the app source, `format/src` mirrors the format core, and `app/decoded` holds manifest/resources/assets. Historical backups, build outputs and signing material are excluded.

## SDK 往返 / SDK round trip
```bash
python3 format/sdk/uolx_build.py format/samples/sdk-demo/demo.uolx-code -o demo.uolx
python3 format/sdk/uolx_preview.py demo.uolx -o demo.html --png demo.png
python3 format/parser/uolx_parse.py demo.uolx
```
预览 PNG 需 Pillow，HTML 预览零依赖。 / PNG preview needs Pillow; HTML preview has zero dependencies.

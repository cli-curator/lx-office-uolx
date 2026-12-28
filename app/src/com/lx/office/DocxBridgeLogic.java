package com.lx.office;
import java.util.ArrayList;
import java.util.List;

/** 8.2 DOCX 桥接校验(借 CasualOffice/core JSON 模型面+最小 API 模式与
 * betteroffice 未改部件原字节保留模式,均 Apache-2.0,自行实现未复制代码;
 * Rust/Wasm 引擎未嵌入申报,现有 DocxTools 导入顶替接口)。
 * 纯逻辑:DOCX 部件清单校验、原字节保留清单、模型面摘要。 */
final class DocxBridgeLogic {
    private DocxBridgeLogic(){}
    static boolean isDocxParts(List<String> parts){
        if(parts==null)return false;
        boolean ct=false,doc=false;
        for(String p:parts){ if("[Content_Types].xml".equals(p))ct=true;
            if("word/document.xml".equals(p))doc=true; }
        return ct&&doc; }
    /** 原字节保留:未被编辑的部件不重写,导出时逐字节继承。 */
    static List<String> preserveParts(List<String> parts){
        List<String> out=new ArrayList<String>();
        if(parts!=null)for(String p:parts)
            if(p.startsWith("word/media/")||p.startsWith("word/embeddings/")
                ||p.equals("word/fontTable.xml")||p.equals("word/theme/theme1.xml")
                ||p.startsWith("docProps/"))out.add(p);
        return out; }
    static String summary(List<String> parts){
        if(!isDocxParts(parts))return "DOCX 桥接:部件不完整,拒绝导入不假装";
        return "DOCX 桥接:部件 "+parts.size()+" 件,原字节保留 "
            +preserveParts(parts).size()+" 件(CasualOffice 模型面接口预留)"; }
}

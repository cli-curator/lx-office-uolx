package com.lx.office;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;

/** Serves exported .uotx from cacheDir/share/ for ACTION_SEND (Drive / other apps). */
public class ShareProvider extends ContentProvider {
    public boolean onCreate(){ return true; }
    File fileFor(Uri uri){
        String name=uri.getLastPathSegment();
        if(name==null) name="document.uotx";
        name=new File(name).getName();
        return new File(new File(getContext().getCacheDir(),"share"),name);
    }
    public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(fileFor(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public String getType(Uri uri){ return "application/octet-stream"; }
    public Cursor query(Uri u,String[] p,String s,String[] a,String o){ return null; }
    public Uri insert(Uri u,ContentValues v){ return null; }
    public int delete(Uri u,String s,String[] a){ return 0; }
    public int update(Uri u,ContentValues v,String s,String[] a){ return 0; }
}

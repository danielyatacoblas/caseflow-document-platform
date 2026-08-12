package com.portfolio.caseflow.storage;import java.io.InputStream;public interface DocumentStorage {void put(String key,String contentType,long size,InputStream data);InputStream get(String key);}

package com.researchteam.security;
import org.springframework.beans.factory.annotation.Value;import org.springframework.stereotype.Service;
import javax.crypto.Cipher;import javax.crypto.spec.GCMParameterSpec;import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;import java.security.SecureRandom;import java.util.*;
@Service public class SensitiveCryptoService {
 private final SecretKeySpec key;private final SecureRandom random=new SecureRandom();
 public SensitiveCryptoService(@Value("${app.security.data-key}")String encoded){try{byte[] raw=Base64.getDecoder().decode(encoded);if(raw.length!=32)throw new IllegalStateException("SENSITIVE_DATA_KEY 必须是32字节Base64");key=new SecretKeySpec(raw,"AES");}catch(IllegalArgumentException e){throw new IllegalStateException("SENSITIVE_DATA_KEY 必须是32字节Base64",e);}}
 public String encrypt(String value){if(value==null||value.isBlank())return null;try{byte[] nonce=new byte[12];random.nextBytes(nonce);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key,new GCMParameterSpec(128,nonce));byte[] encrypted=c.doFinal(value.getBytes(StandardCharsets.UTF_8));byte[] all=new byte[nonce.length+encrypted.length];System.arraycopy(nonce,0,all,0,nonce.length);System.arraycopy(encrypted,0,all,nonce.length,encrypted.length);return "v1."+Base64.getEncoder().encodeToString(all);}catch(Exception e){throw new IllegalStateException("敏感数据加密失败",e);}}
 public String decrypt(String value){if(value==null)return null;try{byte[] all=Base64.getDecoder().decode(value.substring(3));byte[] nonce=Arrays.copyOfRange(all,0,12);byte[] encrypted=Arrays.copyOfRange(all,12,all.length);Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key,new GCMParameterSpec(128,nonce));return new String(c.doFinal(encrypted),StandardCharsets.UTF_8);}catch(Exception e){throw new IllegalStateException("敏感数据解密失败",e);}}
 public String mask(String value,int tail){if(value==null||value.isBlank())return null;int n=Math.min(tail,value.length());return "****"+value.substring(value.length()-n);}
}

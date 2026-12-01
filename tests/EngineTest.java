package com.prismled.control;
public class EngineTest {
static void eq(int a,int b){if(a!=b)throw new AssertionError(a+" != "+b);}
static void bytes(byte[] actual,int... expected){eq(actual.length,expected.length);for(int i=0;i<expected.length;i++)eq(actual[i]&255,expected[i]);}
public static void main(String[] args){
bytes(Engine.color(0x123456,0),0x7e,7,5,3,0x12,0x34,0x56,0x10,0xef);
bytes(Engine.color(0x123456,1),0x7e,0,5,3,0x12,0x34,0x56,0,0xef);
bytes(Engine.power(true,0),0x7e,4,4,0xf0,0,1,0xff,0,0xef);
bytes(Engine.power(false,1),0x7e,0,4,0,0,0,0xff,0,0xef);
bytes(Engine.brightness(100,0),0x7e,4,1,100,0,0,0,0,0xef);
bytes(Engine.brightness(-1,1),0x7e,0,1,0,0,0,0,0,0xef);
for(int i=0;i<3;i++){eq(Engine.effect(15,0,i,0,0,0),Engine.FLAG[i]);eq(Engine.effect(16,0,i+.7,0,0,0),Engine.FLAG[i]);}
eq(Engine.scale(0xffffff,0),0);eq(Engine.scale(0xffffff,1),0xffffff);eq(Engine.mix(0,0xffffff,.5),0x808080);eq(Engine.MODES.length,25);bytes(Engine.power(true,2),0x7e,4,4,1,0,1,255,0,0xef);bytes(Engine.color(0x123456,2),0x7e,7,5,3,0x12,0x34,0x56,0x10,0xef);bytes(Engine.brightness(100,2),0x7e,4,1,100,3,255,255,0,0xef);bytes(Engine.color(0x123456,3),0x69,0x96,5,2,0x12,0x34,0x56);bytes(Engine.power(false,3),0x69,0x96,2,1,0);bytes(Engine.color(0x123456,4),0x7e,7,5,3,0x12,0x34,0x56,0x0a,0xef);
for(int mode=0;mode<25;mode++)for(int i=0;i<1000;i++){int color=Engine.effect(mode,0x123456,i/9.0,(i%100)/99.0,(i%50)/49.0,(i%10)/9.0);if(color<0||color>0xffffff)throw new AssertionError("mode "+mode);}
System.out.println("PASS: 6 BLE packets, flag order, brightness/mix, 25,000 effect samples.");}}
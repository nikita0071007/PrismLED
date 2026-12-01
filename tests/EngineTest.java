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
bytes(Engine.mrPower(true,false),0xbc,1,1,1,0x55);
bytes(Engine.mrPower(false,false),0xbc,1,1,0,0x55);
bytes(Engine.mrPower(true,true),0xbc,1,1,0,0x55);
bytes(Engine.mrColor(0xff0000,0),0xbc,4,6,0,0,3,232,0,0,0x55);
bytes(Engine.mrColor(0x00ff00,0),0xbc,4,6,0,120,3,232,0,0,0x55);
bytes(Engine.mrColor(0x0000ff,0),0xbc,4,6,0,240,3,232,0,0,0x55);
bytes(Engine.mrColor(0xffffff,0),0xbc,4,6,0,0,0,0,0,0,0x55);
bytes(Engine.mrColor(0xff0000,2),0xbc,4,6,0,120,3,232,0,0,0x55);
bytes(Engine.mrBrightness(500),0xbc,5,6,1,244,0,0,0,0,0x55);
eq(Engine.mrLevel(0x800000),502);eq(Engine.mrLevel(0xffffff),1000);
eq(Engine.orderFromObservation("GBR"),3);eq(Engine.orderFromObservation("RRG"),-1);
for(int o=0;o<6;o++){String p=Engine.ORDERS[o];for(int c=0;c<3;c++){int desired=255<<(16-8*c);int input=Engine.reorder(desired,o);int recovered=0;for(int i=0;i<3;i++){int j="RGB".indexOf(p.charAt(i));recovered|=(input>>(16-8*i)&255)<<(16-8*j);}eq(recovered,desired);}}
eq(Engine.NATIVE.length,117);eq(Engine.MR_PALETTE.length,140);eq(Engine.MR_PALETTE[0],0xff0000);eq(Engine.MR_PALETTE[40],0xffff00);eq(Engine.MR_PALETTE[100],0x0000ff);bytes(Engine.mrMicSensitivity(65),0xbc,18,1,65,0x55);bytes(Engine.mrEffect(10),0xbc,6,2,0,10,0x55);bytes(Engine.mrEffect(117),0xbc,6,2,0,117,0x55);bytes(Engine.mrSpeed(45),0xbc,8,1,45,0x55);bytes(Engine.mrDirection(true),0xbc,7,1,1,0x55);bytes(Engine.mrMic(true),0xbc,15,1,1,0x55);bytes(Engine.mrMicMode(4),0xbc,17,1,4,0x55);eq(Engine.mrLevel(Engine.effect(15,0,1.5,0,0,0)),1000);System.out.println("PASS: MR Star native commands and catalog, flag normalization, legacy and color tests.");}}
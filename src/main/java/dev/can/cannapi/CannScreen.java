package dev.can.cannapi;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class CannScreen extends Screen {
    public CannScreen(){super(Text.literal("CannAPI Client"));}

    @Override
    public void render(DrawContext c,int mx,int my,float delta){
        renderBackground(c);
        c.fill(0,0,width,height,0xB0070610);
        int x=width/2-230,y=height/2-132;
        c.fill(x+3,y+4,x+463,y+268,0x65000000);
        c.fill(x,y,x+460,y+264,0xF0111018);
        c.fill(x,y,x+460,y+2,CannApiClient.accent);
        c.fill(x,y,x+104,y+264,0xFF0C0B12);
        c.drawTextWithShadow(textRenderer,"CANNAPI",x+15,y+16,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,"CLIENT  /  1.2",x+15,y+31,0xFF8F879F);
        c.fill(x+12,y+49,x+91,y+50,0xFF393342);
        c.drawTextWithShadow(textRenderer,"MODULES",x+15,y+62,CannApiClient.accent);
        c.drawTextWithShadow(textRenderer,"HUD Editor",x+15,y+86,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,"Profiles",x+15,y+108,0xFFAAA3B5);
        c.drawTextWithShadow(textRenderer,"Visuals",x+15,y+130,0xFFAAA3B5);
        c.drawTextWithShadow(textRenderer,"SETTINGS",x+15,y+165,CannApiClient.accent);
        c.drawTextWithShadow(textRenderer,"Trail: "+(CannApiClient.greenTrail?"ON":"OFF"),x+15,y+186,0xFFD6D0DF);
        c.drawTextWithShadow(textRenderer,"Crit sound: "+(CannApiClient.critSound?"ON":"OFF"),x+15,y+205,0xFFD6D0DF);
        c.drawTextWithShadow(textRenderer,"Right Shift",x+15,y+240,0xFF777183);

        c.drawTextWithShadow(textRenderer,"HUD & CLIENT MODULES",x+119,y+14,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,"Click a widget to toggle  |  Right-click in editor for settings",x+119,y+28,0xFF928A9F);
        for(int i=0;i<CannApiClient.HUD_NAMES.length;i++){
            int col=i%3,row=i/3;
            int bx=x+116+col*110,by=y+47+row*20;
            boolean on=CannApiClient.isHudEnabled(i);
            boolean hover=mx>=bx&&mx<=bx+103&&my>=by&&my<=by+17;
            c.fill(bx,by,bx+103,by+17,hover?0xFF302A3B:0xFF211E29);
            c.fill(bx,by,bx+2,by+17,on?CannApiClient.accent:0xFF484351);
            c.drawTextWithShadow(textRenderer,CannApiClient.HUD_NAMES[i],bx+7,by+5,0xFFE9E5EF);
            c.fill(bx+87,by+5,bx+98,by+13,on?0xFF69D99A:0xFF514B59);
        }
        c.drawTextWithShadow(textRenderer,"IZ: "+(CannApiClient.greenTrail?"ON":"OFF")+"   |   30 HUD WIDGETS",x+119,y+252,0xFF9B93A8);
        super.render(c,mx,my,delta);
    }

    @Override
    public boolean mouseClicked(double mx,double my,int button){
        int x=width/2-230,y=height/2-132;
        if(button==0&&mx>=x+8&&mx<=x+98&&my>=y+77&&my<=y+99){client.setScreen(new CannHudEditorScreen());return true;}
        if(button==0&&mx>=x+8&&mx<=x+98&&my>=y+180&&my<=y+200){CannApiClient.greenTrail=!CannApiClient.greenTrail;CannApiClient.saveSettings();return true;}
        if(button==0&&mx>=x+8&&mx<=x+98&&my>=y+200&&my<=y+221){CannApiClient.critSound=!CannApiClient.critSound;CannApiClient.saveSettings();return true;}
        if(button==0){
            for(int i=0;i<CannApiClient.HUD_NAMES.length;i++){
                int col=i%3,row=i/3,bx=x+116+col*110,by=y+47+row*20;
                if(mx>=bx&&mx<=bx+103&&my>=by&&my<=by+17){
                    CannApiClient.setHudEnabled(i,!CannApiClient.isHudEnabled(i));return true;
                }
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}
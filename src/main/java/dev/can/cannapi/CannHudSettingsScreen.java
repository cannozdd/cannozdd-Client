package dev.can.cannapi;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class CannHudSettingsScreen extends Screen {
    private final int hudId;
    public CannHudSettingsScreen(int id) { super(Text.literal("HUD Settings")); this.hudId=id; }

    @Override
    public void render(DrawContext c,int mx,int my,float delta) {
        renderBackground(c);
        c.fill(0,0,width,height,0xA0080710);
        int x=width/2-125,y=height/2-78;
        c.fill(x,y,x+250,y+156,0xF0181521);
        c.fill(x,y,x+250,y+2,CannApiClient.accent);
        c.drawTextWithShadow(textRenderer,"WIDGET SETTINGS",x+14,y+13,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,CannApiClient.HUD_NAMES[hudId],x+14,y+34,CannApiClient.accent);
        c.drawTextWithShadow(textRenderer,"Status",x+14,y+63,0xFFBDB6C9);
        c.drawTextWithShadow(textRenderer,CannApiClient.isHudEnabled(hudId)?"ENABLED":"DISABLED",x+160,y+63,CannApiClient.isHudEnabled(hudId)?0xFF69D99A:0xFFFF7777);
        c.fill(x+14,y+82,x+236,y+83,0xFF393342);
        c.drawTextWithShadow(textRenderer,"Accent color",x+14,y+96,0xFFBDB6C9);
        int[] colors={0xFFB58CFF,0xFF79D6C3,0xFFFFA86B,0xFF55D879,0xFFFF6688,0xFF62B9FF};
        for(int i=0;i<colors.length;i++){
            int sx=x+14+i*34;c.fill(sx,y+114,sx+23,y+132,colors[i]);
            if(CannApiClient.accent==colors[i])c.fill(sx-2,y+111,sx+25,y+113,0xFFFFFFFF);
        }
        c.drawTextWithShadow(textRenderer,"Sol tik: ac/kapat   |   Sag tik: geri",x+14,y+143,0xFF9B93A8);
        super.render(c,mx,my,delta);
    }
    @Override
    public boolean mouseClicked(double mx,double my,int button) {
        int x=width/2-125,y=height/2-78;
        if(button==0&&mx>=x+145&&mx<=x+238&&my>=y+52&&my<=y+76){
            CannApiClient.setHudEnabled(hudId,!CannApiClient.isHudEnabled(hudId));return true;
        }
        if(button==0&&my>=y+108&&my<=y+136){
            int i=(int)((mx-(x+14))/34);
            int[] colors={0xFFB58CFF,0xFF79D6C3,0xFFFFA86B,0xFF55D879,0xFFFF6688,0xFF62B9FF};
            if(i>=0&&i<colors.length){CannApiClient.accent=colors[i];CannApiClient.saveSettings();return true;}
        }
        if(button==1){client.setScreen(new CannHudEditorScreen());return true;}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}
package dev.can.cannapi;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class CannHudEditorScreen extends Screen {
    private int dragging = -1;
    private int dragOffsetX, dragOffsetY;
    public CannHudEditorScreen() { super(Text.literal("CannAPI HUD Editor")); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        renderBackground(c);
        c.fill(0,0,width,height,0xA0080710);
        c.fill(12,12,width-12,42,0xF0181521);
        c.fill(12,12,width-12,14,CannApiClient.accent);
        c.drawTextWithShadow(textRenderer,"CANNAPI  /  HUD EDITOR",22,23,0xFFFFFFFF);
        c.drawTextWithShadow(textRenderer,"Sol tik: tası   |   Sag tik: ayarlar   |   ESC: cikis",width-245,23,0xFFB8B0C6);

        for(int i=0;i<CannApiClient.HUD_NAMES.length;i++) {
            if(!CannApiClient.isHudEnabled(i)) continue;
            int x = i==7 ? width/2-9 : CannApiClient.getHudX(i,width);
            int y = i==7 ? height/2-9 : CannApiClient.getHudY(i,height);
            int w = previewWidth(i), h = previewHeight(i);
            boolean selected = dragging==i;
            c.fill(x-2,y-2,x+w+2,y+h+2,selected?0xFFFFFFFF:0xFF655A78);
            c.fill(x,y,x+w,y+h,0xE51A1722);
            c.fill(x,y,x+w,y+2,CannApiClient.accent);
            if(i==7) {
                c.fill(x+w/2-1,y+2,x+w/2+1,y+h-2,CannApiClient.accent);
                c.fill(x+2,y+h/2-1,x+w-2,y+h/2+1,CannApiClient.accent);
            } else if(i==6) {
                c.fill(x+7,y+7,x+39,y+39,0xFF292637);
                c.drawTextWithShadow(textRenderer,"SKIN",x+12,y+19,0xFFBEB5D0);
                c.drawTextWithShadow(textRenderer,"TARGET HUD",x+48,y+9,0xFFFFFFFF);
                c.drawTextWithShadow(textRenderer,"20.0 HP  /  ARMOR",x+48,y+24,0xFFBDEFCF);
                c.fill(x+48,y+43,x+w-8,y+50,0xFF5BD895);
            } else {
                String value=i<7?CannApiClient.HUD_NAMES[i]:CannApiClient.hudValue(i);
                if(value.length()>25)value=value.substring(0,22)+"...";
                c.drawTextWithShadow(textRenderer,value,x+7,y+Math.max(6,(h-8)/2),0xFFFFFFFF);
            }
        }
        c.drawTextWithShadow(textRenderer,"Her ogeyi ayri tasiyabilir, sag tikla kendi ayarlarini acabilirsin.",18,height-22,0xFFD0C9DA);
        super.render(c,mouseX,mouseY,delta);
    }

    private int previewWidth(int id) {
        if(id==7)return 18;
        if(id<7)return switch(id){case 1->142;case 2->112;case 3->78;case 4->76;case 5->104;case 6->178;default->82;};
        return Math.min(220,Math.max(90,textRenderer.getWidth(CannApiClient.hudValue(id))+16));
    }
    private int previewHeight(int id) { return id==3?78:id==4?22:id==6?76:22; }

    @Override
    public boolean mouseClicked(double mx,double my,int button) {
        for(int i=CannApiClient.HUD_NAMES.length-1;i>=0;i--) {
            if(!CannApiClient.isHudEnabled(i))continue;
            int x=i==7?width/2-9:CannApiClient.getHudX(i,width);
            int y=i==7?height/2-9:CannApiClient.getHudY(i,height);
            int w=previewWidth(i),h=previewHeight(i);
            if(mx>=x-3&&mx<=x+w+3&&my>=y-3&&my<=y+h+3) {
                if(button==1) { client.setScreen(new CannHudSettingsScreen(i)); return true; }
                if(button==0&&i!=7) { dragging=i;dragOffsetX=(int)mx-x;dragOffsetY=(int)my-y;return true; }
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override
    public boolean mouseDragged(double mx,double my,int button,double dx,double dy) {
        if(dragging>=0&&button==0) {
            int x=Math.max(0,Math.min(width-previewWidth(dragging),(int)mx-dragOffsetX));
            int y=Math.max(48,Math.min(height-previewHeight(dragging)-28,(int)my-dragOffsetY));
            CannApiClient.setHudPosition(dragging,x,y);return true;
        }
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override
    public boolean mouseReleased(double mx,double my,int button) {
        if(button==0&&dragging>=0){dragging=-1;CannApiClient.saveSettings();return true;}
        return super.mouseReleased(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}
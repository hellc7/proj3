package core;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;
import edu.princeton.cs.algs4.StdDraw;
import org.checkerframework.checker.units.qual.C;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.awt.Font;
import java.io.File;

public class Main {
    private static final String FILE_NAME="data.txt";

    private static Integer playerX;
    private static Integer playerY;

    private static long SEED;

    private static void save(){
        Out out=new Out(FILE_NAME);
        out.println(SEED);
        out.println(playerX);
        out.println(playerY);
        out.close();
    }

    private static void load(){
        File file=new File(FILE_NAME);
        if(file.exists()){
            In in=new In(file);
            SEED=Long.parseLong(in.readLine());
            playerX=Integer.parseInt(in.readLine());
            playerY=Integer.parseInt(in.readLine());
        }
    }

    public static void tryMove(TETile[][] world,int dx,int dy){
        if(world[playerX+dx][playerY+dy]==Tileset.FLOOR){
            world[playerX+dx][playerY+dy]=Tileset.AVATAR;
            world[playerX][playerY]=Tileset.FLOOR;
            playerX+=dx;
            playerY+=dy;
        }
    }

    private static void drawTitle(){
        StdDraw.clear(StdDraw.BLACK);
        StdDraw.setXscale(0, 1);
        StdDraw.setYscale(0, 1);
        StdDraw.setPenColor(StdDraw.WHITE);
        Font font_big=new Font("Monaco", Font.BOLD, 50);
        StdDraw.setFont(font_big);
        StdDraw.text(0.5, 0.8, "CS61B: BYOW");
        Font font_small=new Font("Monaco", Font.BOLD, 30);
        StdDraw.setFont(font_small);
    }

    private static void enterSeed(){
        drawTitle();
        StdDraw.text(0.5, 0.5, "Enter seed followed by S");
        String seed="";
        while(true){
            if(StdDraw.hasNextKeyTyped()){
                char c=StdDraw.nextKeyTyped();
                c=Character.toLowerCase(c);
                if(c=='s')
                    break;
                seed+=c;
                drawTitle();
                StdDraw.text(0.5, 0.5, "Enter seed followed by S");
                StdDraw.text(0.5,0.3,seed);
            }
        }
        SEED=Long.parseLong(seed);
    }

    private static void menu(){
        drawTitle();
        StdDraw.text(0.5, 0.5, "(N) New Game");
        StdDraw.text(0.5, 0.3, "(L) Load Game");
        StdDraw.text(0.5, 0.1, "(Q) Quit Game");
        StdDraw.show();
        while(true){
            if(StdDraw.hasNextKeyTyped()){
                char c=StdDraw.nextKeyTyped();
                c=Character.toLowerCase(c);
                if(c=='n'){
                    enterSeed();
                    break;
                }
                if(c=='q')
                    System.exit(0);
                if(c=='l'){
                    load();
                    break;
                }
            }
        }
    }

    private static void HUD(TETile[][] world){
        int mouseX=(int)StdDraw.mouseX(),mouseY=(int)StdDraw.mouseY();
        String name="";
        if(0<=mouseX&&mouseX<world.length&&0<=mouseY&&mouseY<world[0].length)
            name=world[mouseX][mouseY].description();
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.textLeft(1,world[0].length+1,name);
        StdDraw.show();
        StdDraw.pause(20);
    }

    private static void game(TERenderer ter, TETile[][] world){
        char c=' ',lst;
        while(true){
            if(StdDraw.hasNextKeyTyped()){
                lst=c;
                c=StdDraw.nextKeyTyped();
                c=Character.toLowerCase(c);
                switch(c){
                    case 'a':
                        tryMove(world,-1,0);
                        break;
                    case 'd':
                        tryMove(world,+1,0);
                        break;
                    case 's':
                        tryMove(world,0,-1);
                        break;
                    case 'w':
                        tryMove(world,0,+1);
                        break;
                    case 'q':
                        if(lst==':'){
                            save();
                            System.exit(0);
                        }
                        break;
                }
            }
            HUD(world);
            World.display(ter,world);
        }
    }

    public static void main(String[] args){
        menu();
        TERenderer ter=new TERenderer();
        TETile[][] world=World.init(SEED,ter);
        if(playerX==null){
            playerX=World.initialPlayerX();
            playerY=World.initialPlayerY();
        }
        world[playerX][playerY]=Tileset.AVATAR;
        game(ter,world);
    }
}

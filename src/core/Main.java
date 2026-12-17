package core;

import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.Out;
import edu.princeton.cs.algs4.StdDraw;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.awt.Font;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.time.Instant;

public class Main {
    private static final String FILE_NAME="data.txt";

    private static final int[] D_X_4={0,0,1,-1};
    private static final int[] D_Y_4={1,-1,0,0};

    private static final long ENEMY_CD=250;
    private static int ENEMY_NUM=3;

    private static Integer playerX;
    private static Integer playerY;
    private static List<Integer> enemyX;
    private static List<Integer> enemyY;

    private static long SEED;

    private static List<Integer> eaten;

    private static void save(){
        Out out=new Out(FILE_NAME);
        out.println(SEED);
        out.println(playerX);
        out.println(playerY);
        for(int i=0;i<ENEMY_NUM;i++){
            out.println(enemyX.get(i));
            out.println(enemyY.get(i));
        }
        for(int i:eaten)
            out.println(i);
        out.close();
    }

    private static void load(){
        File file=new File(FILE_NAME);
        if(file.exists()){
            In in=new In(file);
            SEED=Long.parseLong(in.readLine());
            playerX=Integer.parseInt(in.readLine());
            playerY=Integer.parseInt(in.readLine());
            for(int i=0;i<ENEMY_NUM;i++){
                enemyX.add(Integer.parseInt(in.readLine()));
                enemyY.add(Integer.parseInt(in.readLine()));
            }
            while(in.hasNextLine())
                eaten.add(Integer.parseInt(in.readLine()));
        }
    }

    public static void tryMove(TETile[][] world,int dx,int dy){
        if(world[playerX+dx][playerY+dy]!=Tileset.WALL){
            playerX+=dx;
            playerY+=dy;
            if(world[playerX][playerY]==Tileset.FLOWER)
                eaten.add(World.getID(playerX,playerY));
            world[playerX][playerY]=Tileset.FLOOR;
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
        if(0>mouseX||mouseX>=world.length||0>mouseY||mouseY>=world[0].length)
            return;
        name=world[mouseX][mouseY].description();
        if(mouseX==playerX&&mouseY==playerY)
            name=Tileset.AVATAR.description();
        for(int i=0;i<ENEMY_NUM;i++){
            if (mouseX==enemyX.get(i)&&mouseY==enemyY.get(i)){
                name=Tileset.ENEMY.description();
                break;
            }
        }
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.textLeft(1,world[0].length+1,name);
        StdDraw.show();
    }

    private static void score(TETile[][] world){
        int cntFloor=0,cntFlower=0;
        for(int i=0;i<world.length;i++){
            for(int j=0;j<world[0].length;j++){
                if(world[i][j]==Tileset.FLOOR)
                    cntFloor++;
                if(world[i][j]==Tileset.FLOWER)
                    cntFlower++;
            }
        }
        StdDraw.setPenColor(StdDraw.WHITE);
        StdDraw.textRight(world.length,world[0].length+1,cntFloor+"/"+(cntFloor+cntFlower));
        StdDraw.show();
    }

    private static boolean win(TETile[][] world){
        for(int i=0;i<world.length;i++)
            for(int j=0;j<world[0].length;j++)
                if(world[i][j]==Tileset.FLOWER)
                    return false;
        return true;
    }

    private static boolean lose(TETile[][] world){
        for(int i=0;i<enemyX.size();i++)
            if(playerX.equals(enemyX.get(i))&&playerY.equals(enemyY.get(i)))
                return true;
        return false;
    }

    private static void enemyMove(TETile[][] world,int enemyID){
        int startX=enemyX.get(enemyID),startY=enemyY.get(enemyID);
        int endX=playerX,endY=playerY;
        int[][] dis=new int[world.length][world[0].length];
        int[][] lst=new int[world.length][world[0].length];
        List<Integer> qx=new ArrayList<>(),qy=new ArrayList<>();
        qx.add(startX);qy.add(startY);
        dis[startX][startY]=1;
        int head=0;
        boolean find=false;
        while(head<qx.size()&&!find){
            for(int i=0;i<4;i++){
                int newX=qx.get(head)+D_X_4[i],newY=qy.get(head)+D_Y_4[i];
                if(0<=newX&&newX<world.length&&0<=newY&&newY<world[0].length){
                    if(dis[newX][newY]==0&&world[newX][newY]!=Tileset.WALL){
                        dis[newX][newY]=1+dis[qx.get(head)][qy.get(head)];
                        lst[newX][newY]=i;
                        qx.add(newX);
                        qy.add(newY);
                        if(newX==endX&&newY==endY){
                            find=true;
                            break;
                        }
                    }
                }
            }
            head++;
        }
        int nowX=qx.getLast(),nowY=qy.getLast();
        int lstX=nowX-D_X_4[lst[nowX][nowY]],lstY=nowY-D_Y_4[lst[nowX][nowY]];
        while(lstX!=startX||lstY!=startY){
            nowX=lstX;nowY=lstY;
            lstX=nowX-D_X_4[lst[nowX][nowY]];lstY=nowY-D_Y_4[lst[nowX][nowY]];
        }
        enemyX.set(enemyID,nowX);
        enemyY.set(enemyID,nowY);
    }

    private static void addEnemy(TETile[][] world){
        int spawnX=World.random.nextInt(world.length),spawnY=World.random.nextInt(world[0].length);
        while((world[spawnX][spawnY]!=Tileset.FLOWER&&world[spawnX][spawnY]!=Tileset.FLOOR)||Math.abs(spawnX-playerX)+Math.abs(spawnY-playerY)<20){
            spawnX=World.random.nextInt(world.length);
            spawnY=World.random.nextInt(world[0].length);
        }
        enemyX.add(spawnX);
        enemyY.add(spawnY);
    }

    private static void refreshEnemy(TETile[][] world){
        int i=0;
        while(i<enemyX.size()){
            int j=i+1;
            while(j<enemyX.size()){
                if(enemyX.get(i).equals(enemyX.get(j))&&enemyY.get(i).equals(enemyY.get(j))){
                    enemyX.remove(j);
                    enemyY.remove(j);
                    continue;
                }
                j++;
            }
            i++;
        }
        for(i=enemyX.size();i<ENEMY_NUM;i++)
            addEnemy(world);
    }

    private static void game(TERenderer ter, TETile[][] world){
        char c=' ',lst;
        long clock=Instant.now().toEpochMilli();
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
            long now=Instant.now().toEpochMilli();
            if(now>=clock+ENEMY_CD){
                for (int i=0;i<ENEMY_NUM;i++)
                    enemyMove(world,i);
                clock+=ENEMY_CD;
            }
            HUD(world);
            score(world);
            StdDraw.pause(20);
            display(ter,world);
            if(win(world)||lose(world))
                break;
            refreshEnemy(world);
        }
        drawTitle();
        StdDraw.text(0.5,0.5,(win(world)?"You win!":"You lose!"));
        StdDraw.show();
    }

    private static void display(TERenderer ter,TETile[][] world){
        TETile tmpPlayer=world[playerX][playerY];
        List<TETile> tmpEnemy=new ArrayList<>();
        for(int i=0;i<ENEMY_NUM;i++)
            tmpEnemy.add(world[enemyX.get(i)][enemyY.get(i)]);
        world[playerX][playerY]=Tileset.AVATAR;
        for(int i=0;i<ENEMY_NUM;i++)
            world[enemyX.get(i)][enemyY.get(i)]=Tileset.ENEMY;
        ter.renderFrame(world);
        world[playerX][playerY]=tmpPlayer;
        for(int i=0;i<ENEMY_NUM;i++)
            world[enemyX.get(i)][enemyY.get(i)]=tmpEnemy.get(i);
    }

    public static void main(String[] args){
        eaten=new ArrayList<>();
        enemyX=new ArrayList<>();
        enemyY=new ArrayList<>();
        menu();
        TERenderer ter=new TERenderer();
        TETile[][] world=World.init(SEED,ter);
        World.updateEaten(world,eaten);
        if(playerX==null){
            playerX=World.initialPlayerX();
            playerY=World.initialPlayerY();
            for(int i=0;i<ENEMY_NUM;i++)
                addEnemy(world);
        }
        world[playerX][playerY]=Tileset.FLOOR;
        game(ter,world);
    }
}

package core;

import org.apache.commons.collections.ArrayStack;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

public class World{
    private static final int WIDTH=80;
    private static final int HEIGHT=50;

    private static final int MAX_ROOM_NUM=20;
    private static final int MIN_ROOM_SIZE=6;
    private static final int MAX_ROOM_SIZE=12;

    private static final int[] D_X_8={0,0,1,-1,1,1,-1,-1};
    private static final int[] D_Y_8={1,-1,0,0,1,-1,1,-1};

    public static Random random;

    private static List<Integer> roomStartX;
    private static List<Integer> roomStartY;
    private static List<Integer> roomEndX;
    private static List<Integer> roomEndY;
    private static int roomNum;

    private static void initWorld(TETile[][] world){
        for(int i=0;i<WIDTH;i++)
            for(int j=0;j<HEIGHT;j++)
                world[i][j]=Tileset.NOTHING;
    }

    private static void drawRoom(TETile[][] world, int startX, int startY, int width,int height){
        int endX=Math.min(startX+width,WIDTH);
        int endY=Math.max(startY-height,-1);
        for(int i=startX;i<endX;i++)
            for(int j=startY;j>endY;j--)
                world[i][j]=Tileset.FLOWER;
        for(int i=startX;i<endX;i++){
            world[i][startY]=Tileset.WALL;
            world[i][endY+1]=Tileset.WALL;
        }
        for(int j=startY;j>endY;j--){
            world[startX][j]=Tileset.WALL;
            world[endX-1][j]=Tileset.WALL;
        }
        roomStartX.add(startX);
        roomStartY.add(startY);
        roomEndX.add(endX);
        roomEndY.add(endY);
        roomNum++;
    }

    private static boolean ifOverlap(TETile[][] world,int startX,int startY,int width,int height){
        int endX=Math.min(startX+width,WIDTH);
        int endY=Math.max(startY-height,-1);
        for(int i=startX;i<endX;i++)
            for(int j=startY;j>endY;j--)
                if(world[i][j]!=Tileset.NOTHING)
                    return true;
        return false;
    }

    private static void generateRoom(TETile[][] world,Random random){
        int i=0;
        for(int j=0;i<MAX_ROOM_NUM&&j<100;j++){
            int startx=random.nextInt(WIDTH-3),starty=random.nextInt(HEIGHT-3)+3,width=random.nextInt(MAX_ROOM_SIZE-MIN_ROOM_SIZE)+MIN_ROOM_SIZE,height=random.nextInt(MAX_ROOM_SIZE-MIN_ROOM_SIZE)+MIN_ROOM_SIZE;
            if(!ifOverlap(world,startx,starty,width,height)){
                drawRoom(world,startx,starty,width,height);
                i++;
            }
        }
    }

    private static boolean ifInRoom(int posX,int posY,int room){
        return (roomStartX.get(room)<=posX&&posX<roomEndX.get(room))&&(roomStartY.get(room)>=posY&&posY>roomEndY.get(room));
    }

    private static void wrapWall(TETile[][] world){
        for(int i=0;i<WIDTH;i++){
            for(int j=0;j<HEIGHT;j++){
                if(world[i][j]!=Tileset.NOTHING)
                    continue;
                for(int k=0;k<8;k++){
                    int newX=i+D_X_8[k],newY=j+D_Y_8[k];
                    if(0<=newX&&newX<WIDTH&&0<=newY&&newY<HEIGHT){
                        if(world[newX][newY]==Tileset.FLOWER){
                            world[i][j]=Tileset.WALL;
                            break;
                        }
                    }
                }
            }
        }
    }

    private static boolean canConnectRoom(TETile[][] world,int room1,int room2){
        int x1=(roomStartX.get(room1)+roomEndX.get(room1))/2,y1=(roomStartY.get(room1)+roomEndY.get(room1))/2;
        int x2=(roomStartX.get(room2)+roomEndX.get(room2))/2,y2=(roomStartY.get(room2)+roomEndY.get(room2))/2;
        int x=x1,y=y1;
        int xstep=(x1==x2?0:(x1>x2?-1:1)),ystep=(y1==y2?0:(y1>y2?-1:1));
        int dx=Math.abs(x2-x1),dy=Math.abs(y2-y1);
        int err=2*dy-dx;
        if(dx>dy){
            while(x!=x2){
                if(world[x][y]!=Tileset.NOTHING)
                    if(!(ifInRoom(x,y,room1)||ifInRoom(x,y,room2)))
                        return false;
                if(err>=0){
                    y+=ystep;
                    err+=2*(dy-dx);
                    if(world[x][y]!=Tileset.NOTHING)
                        if(!(ifInRoom(x,y,room1)||ifInRoom(x,y,room2)))
                            return false;
                }
                else
                    err+=2*dy;
                x+=xstep;
            }
        }
        else{
            while(y!=y2){
                if(world[x][y]!=Tileset.NOTHING)
                    if(!(ifInRoom(x,y,room1)||ifInRoom(x,y,room2)))
                        return false;
                if(err>=0){
                    x+=xstep;
                    err+=2*(dx-dy);
                    if(world[x][y]!=Tileset.NOTHING)
                        if(!(ifInRoom(x,y,room1)||ifInRoom(x,y,room2)))
                            return false;
                }
                else
                    err+=2*dx;
                y+=ystep;
            }
        }
        return true;
    }

    private static void connectRoom(TETile[][] world,int room1,int room2){
        int x1=(roomStartX.get(room1)+roomEndX.get(room1))/2,y1=(roomStartY.get(room1)+roomEndY.get(room1))/2;
        int x2=(roomStartX.get(room2)+roomEndX.get(room2))/2,y2=(roomStartY.get(room2)+roomEndY.get(room2))/2;
        int x=x1,y=y1;
        int xstep=(x1==x2?0:(x1>x2?-1:1)),ystep=(y1==y2?0:(y1>y2?-1:1));
        int dx=Math.abs(x2-x1),dy=Math.abs(y2-y1);
        int err=2*dy-dx;
        if(dx>dy){
            while(x!=x2){
                world[x][y]=Tileset.FLOWER;
                if(err>=0){
                    y+=ystep;
                    err+=2*(dy-dx);
                    world[x][y]=Tileset.FLOWER;
                }
                else
                    err+=2*dy;
                x+=xstep;
            }
        }
        else{
            while(y!=y2){
                world[x][y]=Tileset.FLOWER;
                if(err>=0){
                    x+=xstep;
                    err+=2*(dx-dy);
                    world[x][y]=Tileset.FLOWER;
                }
                else
                    err+=2*dx;
                y+=ystep;
            }
        }
        wrapWall(world);
    }

    private static void generateCorridor(TETile[][] world,Random random){
        int[] anc=new int[roomNum];
        for(int i=0;i<roomNum;i++)
            anc[i]=i;
        while(true){
            int room1=random.nextInt(roomNum),room2=random.nextInt(roomNum);
            int anc1=room1,anc2=room2;
            while(anc1!=anc[anc1])
                anc1=anc[anc1];
            while(anc2!=anc[anc2])
                anc2=anc[anc2];
            if(canConnectRoom(world,room1,room2)){
                connectRoom(world,room1,room2);
                anc[anc1]=anc2;
            }
            int cnt=0;
            for(int i=0;i<roomNum;i++)
                if(anc[i]==i)
                    cnt++;
            if(cnt==1)
                break;
        }
    }

    public static TETile[][] init(long seed,TERenderer ter){
        roomStartX=new ArrayList<>();
        roomStartY=new ArrayList<>();
        roomEndX=new ArrayList<>();
        roomEndY=new ArrayList<>();
        TETile[][] world=new TETile[WIDTH][HEIGHT];
        initWorld(world);
        ter.initialize(WIDTH,HEIGHT+2);
        random=new Random(seed);
        generateRoom(world,random);
        generateCorridor(world,random);
        return world;
    }

    public static int initialPlayerX(){
        return (roomStartX.get(0)+roomEndX.get(0))/2;
    }

    public static int initialPlayerY(){
        return (roomStartY.get(0)+roomEndY.get(0))/2;
    }

    public static int getID(int posX,int posY){
        return posX*HEIGHT+posY;
    }

    public static  void updateEaten(TETile[][] world,List<Integer> eaten){
        for(int i:eaten)
            world[i/HEIGHT][i%HEIGHT]=Tileset.FLOOR;
    }
}

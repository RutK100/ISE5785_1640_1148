package renderer;

import primitives.Point;
import primitives.Ray;
import primitives.Vector;
import primitives.*;

import static primitives.Point.ZERO;

public class Camera {
   private  Point p0;
   private Vector vTo;
   private Vector vUp;
   private Vector vRight;
   private double width=0;
   private double height=0;
   private double distance=0;
private Camera() {
    p0= null;
    vTo= null;
    vUp= null;
    vRight=null;
}
 public Camera(Point p0, Vector vTo, Vector vUp) {
     this.p0 = p0;
     this.vTo = vTo;
     this.vUp = vUp;
     vRight= vTo.crossProduct(vUp).normalize();
 }
 public Ray constructRay(int nX, int nY, int j, int i) {
     return null;
 };
 public Camera setVpSize(double width, double height) {
     this.width = width;
     this.height = height;
     return this;
 }
 //gets


    public Vector getvTo() {
        return vTo;
    }

    public Vector getvUp() {
        return vUp;
    }

    public Vector getvRight() {
        return vRight;
    }



    //setDirection #1
 public void setDirection(Vector  vTo, Vector vUp) {
     if ((vTo.dotProduct(vUp))==0)
     {
         this.vTo = vTo.normalize();
         this.vUp = vUp.normalize();
         this.vRight = vTo.crossProduct(vUp).normalize();
     }
     else
     {
        throw new  IllegalArgumentException ("vTo and vUp are not orthogonal.");
     }
 }
 //setDirection #2
 public void setDirection(Point  pAim, Vector vUp) {
     vTo = pAim.subtract(this.p0).normalize();
     vRight = vTo.crossProduct(vUp).normalize();
     this.vUp = vRight.crossProduct(vTo).normalize();
 }
 //setDirection #3
 public Camera setDirection(Point  pAim) {
     Vector vY= new Vector(0,1,0);


     this.vTo = direction.normalize();
     return this;
 }



 public static Builder getBuilder() {
     return null;
 }

//class Builder
    public static class Builder
    {
        private final Camera camera;
        public Builder(Camera camera) {
            this.camera=camera;
        }

        public Builder() {
            this.camera = new Camera().clone();


        }
    }



}

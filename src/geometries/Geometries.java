package geometries;

import primitives.Point;
import primitives.Ray;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static primitives.Util.isZero;

public class Geometries implements Intersectable{
    private List<Intersectable>_geometries=new LinkedList<>();

   public Geometries(){}
   public Geometries (Intersectable...geometries){};
 public void add(Intersectable...geometries){};

    @Override
    public List<Point> findIntersections(Ray ray) {
      return null;
    }
}
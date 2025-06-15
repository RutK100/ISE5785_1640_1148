package primitives;

public class Material {
   public Double3 ka=new Double3(0.05);
   public Double3 kd =Double3.ZERO;
   public Double3 ks= Double3.ZERO;
    // public Double3 kd = new Double3(0.5);
    //public Double3 ks = new Double3(0.5);

    public Double3 kt = Double3.ZERO;
   public Double3 kr = Double3.ZERO;

    public int nsh=0;

    public Material setNsh(int nsh) {
        this.nsh = nsh;
        return this;
    }

    public Material setKd(Double3 kd) {
        this.kd = kd;
        return this;
    }
    public Material setKd(double kd) {
        this.kd = new Double3(kd);
        return this;
    }

    public Material setKs(Double3 ks) {
        this.ks = ks;
        return this;
    }
    public Material setKs(double ks) {
        this.ks = new Double3(ks);
        return this;
    }

    public Material setKa(Double3 ka){
       this.ka=ka;
       return this;
   }
    public Material setKa(Double ka){
        this.ka= new Double3(ka);
        return this;
    }

    public Material setKt(Double3 kt) {
        this.kt = kt;
        return this;
    }
    public Material setKt(double kt) {
        this.kt = new Double3(kt);
        return this;
    }



    public Material setKr(Double3 kr) {
        this.kr = kr;
        return this;
    }
    public Material setKr(double kr) {
        this.kr = new Double3(kr);
        return this;
    }



}
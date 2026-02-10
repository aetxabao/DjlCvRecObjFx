package edu.masanz.da.dcrof.dto;

public class Rect {

    public double left;
    public double top;
    public double right;
    public double bottom;

    public Rect() {
    }

    public void setPoints(double left, double top, double right, double bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    public void setPointSize(double x, double y, double width, double height) {
        left = x;
        top = y;
        right = x + width;
        bottom = y + height;
    }

    public void sort() {
        if (left > right) {
            double temp = left;
            left = right;
            right = temp;
        }
        if (top > bottom) {
            double temp = top;
            top = bottom;
            bottom = temp;
        }
    }

    public double width() {
        return right - left;
    }

    public double height() {
        return bottom - top;
    }

    public void scale(double width, double height) {
        left *= width;
        top *= height;
        right *= width;
        bottom *= height;
    }

    public Rect copy() {
        Rect copy = new Rect();
        copy.left = this.left;
        copy.top = this.top;
        copy.right = this.right;
        copy.bottom = this.bottom;
        return copy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Rect r = (Rect) o;
        return left == r.left && top == r.top && right == r.right && bottom == r.bottom;
    }
    @Override
    public int hashCode() {
        int result = 17;
        long temp;
        temp = Double.doubleToLongBits(left);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(top);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(right);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        temp = Double.doubleToLongBits(bottom);
        result = 31 * result + (int) (temp ^ (temp >>> 32));
        return result;
    }
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(32);
        sb.append("Rect("); sb.append(left); sb.append(", ");
        sb.append(top); sb.append(" - "); sb.append(right);
        sb.append(", "); sb.append(bottom); sb.append(")");
        sb.append("[").append(width()).append(" x ").append(height()).append("]");
        return sb.toString();
    }
}

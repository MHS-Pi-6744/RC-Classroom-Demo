package first;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Inch;
import static org.wpilib.units.Units.Inches;
import org.jspecify.annotations.NullMarked;
import org.wpilib.units.AngleUnit;
import org.wpilib.units.DistanceUnit;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;
import org.wpilib.units.measure.Per;

/// Constants: Global Constants for robot code
@NullMarked
public final class Constants {
  private Constants() {
    // appeasing strict mode
  }

  public final static double ELEVATOR_GEARING = 1.0;
  public final static double CARRIAGE_MASS = 1.0;
  public final static double ELEVATOR_DRUM_RADIUS = 1.0;
  public final static double MIN_ELEVATOR_HEIGHT = 0.0;
  public final static double MAX_ELEVATOR_HEIGHT = 100000.0;
  public final static Per<AngleUnit, DistanceUnit> ELEVATOR_CONVERSION =
      Degrees.of(12).per(Inch);

  public final static String formatAngle(Angle ang, AngleUnit unit) {
    return String.format("[ %,.2f %s ]", ang.in(unit), unit.symbol());
  }

  public final static String formatAngle(Angle ang) {
    return formatAngle(ang, Degrees);
  }

  public final static String formatDist(Distance dist, DistanceUnit unit) {
    return String.format("[ %,.2f %s ]", dist.in(unit), unit.symbol());
  }

  public final static String formatDist(Distance dist) {
    return formatDist(dist, Inches);
  }
}

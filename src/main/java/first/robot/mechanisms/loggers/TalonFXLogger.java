package first.robot.mechanisms.loggers;

import org.wpilib.epilogue.CustomLoggerFor;
import org.wpilib.epilogue.logging.ClassSpecificLogger;
import org.wpilib.telemetry.TelemetryTable;

import com.ctre.phoenix6.hardware.TalonFX;

@CustomLoggerFor(TalonFX.class)
public class TalonFXLogger extends ClassSpecificLogger<TalonFX> {
  public TalonFXLogger() {
    super(TalonFX.class);
  }

  @Override
  public void update(TelemetryTable backend, TalonFX motor) {
    motor.logTo(backend);
  }
}

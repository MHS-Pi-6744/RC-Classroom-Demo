package first.robot.opmodes;

import static org.wpilib.units.Units.Degree;

import org.wpilib.opmode.PeriodicOpMode;
import org.wpilib.opmode.Utility;

import first.robot.Robot;

@Utility
public class ElevatorOpMode extends PeriodicOpMode { 
    private final Robot robot;

    public ElevatorOpMode(Robot robot) {
        this.robot = robot;
        this.robot.c_pilot.a().onTrue(this.robot.elevator.move_to(Degree.of(20)));
        this.robot.c_pilot.b().onTrue(this.robot.elevator.move_to(Degree.of(0)));
    }

    @Override
    public void disabledPeriodic() {
        /* Called on every robot period while the robot is disabled. */
    }

    @Override
    public void start() {
        /* Called once when the robot is enabled. */
    }

    @Override
    public void periodic() {
        robot.elevator.simulationPeriodic();
    }

    @Override
    public void end() {
        /* Called when the robot is disabled (after previously being enabled). */
    }

    @Override
    public void close() {
        /* Called when the opmode is de-selected / no additional methods will be called. */
    }

}

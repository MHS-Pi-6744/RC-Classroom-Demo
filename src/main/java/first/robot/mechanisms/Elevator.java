package first.robot.mechanisms;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Meters;
import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.RotationsPerSecond;
import static org.wpilib.units.Units.Second;
import static org.wpilib.units.Units.Seconds;
import static org.wpilib.units.Units.Volts;

import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.epilogue.Logged;
import org.wpilib.math.system.DCMotor;
import org.wpilib.simulation.BatterySim;
import org.wpilib.simulation.ElevatorSim;
import org.wpilib.simulation.RoboRioSim;
import org.wpilib.smartdashboard.Mechanism2d;
import org.wpilib.smartdashboard.MechanismLigament2d;
import org.wpilib.smartdashboard.MechanismRoot2d;
import org.wpilib.system.RobotController;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.telemetry.TelemetryTable;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Distance;

import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusCode;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.PositionDutyCycle;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.sim.ChassisReference;
import com.ctre.phoenix6.sim.TalonFXSimState;

import first.Constants;

@Logged
public class Elevator implements Mechanism {
    private final TalonFX m_talon;
    private final TalonFXSimState s_talon;
    private final DCMotor elevatorGearbox = DCMotor.getKrakenX60(1);
    private PositionDutyCycle c_position;
    private final TelemetryTable t_table;

    // Simulation classes help us simulate what's going on, including gravity.
    private final ElevatorSim elevatorSim =
        new ElevatorSim(
            elevatorGearbox,
            Constants.ELEVATOR_GEARING,
            Constants.CARRIAGE_MASS,
            Constants.ELEVATOR_DRUM_RADIUS,
            Constants.MIN_ELEVATOR_HEIGHT,
            Constants.MAX_ELEVATOR_HEIGHT,
            true,
            0,
            0.01,
            0.0);

    // Create a Mechanism2d visualization of the elevator
    private final Mechanism2d mech2d = new Mechanism2d(20, 50);
    private final MechanismRoot2d mech2dRoot = mech2d.getRoot("Elevator Root", 10, 0);
    private final MechanismLigament2d elevatorMech2d =
        mech2dRoot.append(new MechanismLigament2d("Elevator", elevatorSim.getPosition(), 90));

    public Elevator(int can_id, CANBus can_bus) {
        t_table = Telemetry.getTable(String.format("Elevator [%s:%d]", can_bus.getName(), can_id));
        m_talon = new TalonFX(can_id, can_bus);

        var configs = new TalonFXConfiguration();
        // in init function, set slot 0 gains
        configs.Slot0.kP = 2.4; // An error of 1 rotation results in 2.4 V output
        configs.Slot0.kI = 0; // no output for integrated error
        configs.Slot0.kD = 0.1; // A velocity of 1 rps results in 0.1 V output

        m_talon.getConfigurator().apply(configs);
        s_talon = m_talon.getSimState();
        s_talon.Orientation = ChassisReference.CounterClockwise_Positive;
        s_talon.setMotorType(TalonFXSimState.MotorType.KrakenX60);
        c_position = new PositionDutyCycle(Degrees.of(0));
    }
    
    public Elevator(int can_id, CANBus can_bus, String name) {
        t_table = Telemetry.getTable(String.format("Elevator [%s]", name));
        m_talon = new TalonFX(can_id, can_bus);

        var configs = new TalonFXConfiguration();
        // in init function, set slot 0 gains
        configs.Slot0.kP = 2.4; // An error of 1 rotation results in 2.4 V output
        configs.Slot0.kI = 0; // no output for integrated error
        configs.Slot0.kD = 0.1; // A velocity of 1 rps results in 0.1 V output

        m_talon.getConfigurator().apply(configs);
        s_talon = m_talon.getSimState();
        s_talon.Orientation = ChassisReference.CounterClockwise_Positive;
        s_talon.setMotorType(TalonFXSimState.MotorType.KrakenX60);
        c_position = new PositionDutyCycle(Degrees.of(0));
    }

    public void simulationPeriodic() {
        // Next, we update it. The standard loop time is 20ms.
        elevatorSim.update(0.020);

        // Finally, we set our simulated encoder's readings and simulated battery voltage
        s_talon.setRawRotorPosition(
            (Angle) Constants.ELEVATOR_CONVERSION.timesDivisor(
                Meters.of(elevatorSim.getPosition())
            )
        );
        s_talon.setRotorVelocity(
            (AngularVelocity) Constants.ELEVATOR_CONVERSION.timesDivisor(
                MetersPerSecond.of(elevatorSim.getVelocity()).times(Seconds.of(1))
            ).per(Second)
        );
        s_talon.setSupplyVoltage(RobotController.getBatteryVoltage());

        // In this method, we update our simulation of what our elevator is doing
        // First, we set our "inputs" (voltages)
        elevatorSim.setInputVoltage(s_talon.getMotorVoltageMeasure().in(Volts));

        // SimBattery estimates loaded battery voltages
        RoboRioSim.setVInVoltage(
            BatterySim.calculateDefaultBatteryLoadedVoltage(elevatorSim.getCurrentDraw()));
    }

    
    public Command move_to(Angle ang) { return run(coroutine -> {
        c_position.Position = ang.in(Rotations);
        log("move_to", m_talon.setControl(c_position));
    })
    .named(String.format(
        "Move To %s",
        Constants.FORMAT_ANGLE(ang)
    ));}

    public Command move_by(Angle ang) { return run(coroutine -> {
        c_position.Position += ang.in(Rotations);
        log("move_by", m_talon.setControl(c_position));
    })
    .named(String.format(
        "Move By %s",
        Constants.FORMAT_ANGLE(ang)
    ));}
    
    public Command move_to(Distance dist) { return run(coroutine -> {
        log("move_to", m_talon.setControl(c_position.withPosition( (Angle) Constants.ELEVATOR_CONVERSION.timesDivisor(dist))));
    })
    .named(String.format(
        "Move To %s",
        Constants.FORMAT_DIST(dist)
    ));}

    public Command move_by(Distance dist) { return run(coroutine -> {
        c_position.Position += Constants.ELEVATOR_CONVERSION.timesDivisor(dist).in(Rotations);
        log("move_by " + Constants.FORMAT_DIST(dist), m_talon.setControl(c_position));
    })
    .named(String.format(
        "Move By %s",
        Constants.FORMAT_DIST(dist)
    ));}

    private void log(String where, StatusCode sc) {
        String s = String.format("%s: %s", sc.getName(), sc.getDescription());
        TelemetryTable t = t_table.getTable("logs");
        t.log(where, s);
    }
    private <T> T log(String where, StatusSignal<T> ss) {
        TelemetryTable t = t_table.getTable("logs");
        switch (ss.getValue()) {
        case Double d:
            t.log(where, String.format( "%,.02f", d));
            break;
        default:
            t.log(where, ss.getValue());
        }
        t.log(where + " Status", ss.getStatus());
        return ss.getValue();
    }
}

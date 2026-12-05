package com.gpm.operations.config;

import com.gpm.operations.domain.WorkOrder;
import com.gpm.operations.domain.enumeration.StatutWO;
import com.gpm.operations.domain.enumeration.WorkOrderEvent;
import java.time.ZonedDateTime;
import java.util.EnumSet;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.action.Action;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

@Configuration
@EnableStateMachineFactory
public class WorkOrderStateMachineConfig extends StateMachineConfigurerAdapter<StatutWO, WorkOrderEvent> {



    @Override
    public void configure(StateMachineStateConfigurer<StatutWO, WorkOrderEvent> states) throws Exception {
        states.withStates().initial(StatutWO.Creation).states(EnumSet.allOf(StatutWO.class)).end(StatutWO.Annule);
    }

    @Override
    public void configure(StateMachineTransitionConfigurer<StatutWO, WorkOrderEvent> transitions) throws Exception {
        transitions
            // Creation -> ExecutionTravaux | Facturation | Annule
            .withExternal()
            .source(StatutWO.Creation)
            .target(StatutWO.ExecutionTravaux)
            .event(WorkOrderEvent.START_EXECUTION)
            .action(setDateHeureDebutReel())
            .and()
            .withExternal()
            .source(StatutWO.Creation)
            .target(StatutWO.Facturation)
            .event(WorkOrderEvent.TO_FACTURATION)
            .and()
            .withExternal()
            .source(StatutWO.Creation)
            .target(StatutWO.Annule)
            .event(WorkOrderEvent.CANCEL)
            .and()
            // ExecutionTravaux -> VerificationWO | Annule
            .withExternal()
            .source(StatutWO.ExecutionTravaux)
            .target(StatutWO.VerificationWO)
            .event(WorkOrderEvent.VERIFY)
            .and()
            .withExternal()
            .source(StatutWO.ExecutionTravaux)
            .target(StatutWO.Annule)
            .event(WorkOrderEvent.CANCEL)
            .and()
            // VerificationWO -> ValidationTechnique | ExecutionTravaux | Annule
            .withExternal()
            .source(StatutWO.VerificationWO)
            .target(StatutWO.ValidationTechnique)
            .event(WorkOrderEvent.VALIDATE_TECH)
            .and()
            .withExternal()
            .source(StatutWO.VerificationWO)
            .target(StatutWO.ExecutionTravaux)
            .event(WorkOrderEvent.RETURN_EXECUTION)
            .and()
            .withExternal()
            .source(StatutWO.VerificationWO)
            .target(StatutWO.Annule)
            .event(WorkOrderEvent.CANCEL)
            .and()
            // ValidationTechnique -> ValidationRessources | VerificationWO | Annule
            .withExternal()
            .source(StatutWO.ValidationTechnique)
            .target(StatutWO.ValidationRessources)
            .event(WorkOrderEvent.VALIDATE_RESOURCES)
            .and()
            .withExternal()
            .source(StatutWO.ValidationTechnique)
            .target(StatutWO.VerificationWO)
            .event(WorkOrderEvent.RETURN_VERIFICATION)
            .and()
            .withExternal()
            .source(StatutWO.ValidationTechnique)
            .target(StatutWO.Annule)
            .event(WorkOrderEvent.CANCEL)
            .and()
            // ValidationRessources -> Facturation | ValidationTechnique
            .withExternal()
            .source(StatutWO.ValidationRessources)
            .target(StatutWO.Facturation)
            .event(WorkOrderEvent.TO_FACTURATION)
            .and()
            .withExternal()
            .source(StatutWO.ValidationRessources)
            .target(StatutWO.ValidationTechnique)
            .event(WorkOrderEvent.RETURN_VALIDATION_TECH)
            .and()
            // Facturation -> Fin | ValidationRessources
            .withExternal()
            .source(StatutWO.Facturation)
            .target(StatutWO.Fin)
            .event(WorkOrderEvent.FINISH)
            .and()
            .withExternal()
            .source(StatutWO.Facturation)
            .target(StatutWO.ValidationRessources)
            .event(WorkOrderEvent.RETURN_VALIDATION_RESOURCES)
            .and()
            // Fin -> ExecutionTravaux (reactivation via ROLE_CAN_ACTIVATE_WO / ROLE_ADMIN)
            .withExternal()
            .source(StatutWO.Fin)
            .target(StatutWO.ExecutionTravaux)
            .event(WorkOrderEvent.REACTIVATE);
    }

    @Override
    public void configure(StateMachineConfigurationConfigurer<StatutWO, WorkOrderEvent> config) throws Exception {
        config.withConfiguration().autoStartup(false);
    }


    private Action<StatutWO, WorkOrderEvent> setDateHeureDebutReel() {
        return context -> {
            WorkOrder wo = context.getMessageHeaders().get("WORK_ORDER", WorkOrder.class);
            if (wo != null) {
                wo.setDateHeureDebutReel(ZonedDateTime.now());
            }
        };
    }
}

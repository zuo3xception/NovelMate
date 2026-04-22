package com.myagent.novelmate.ai.config;

import com.myagent.novelmate.ai.workflow.ContinuationState;
import com.myagent.novelmate.ai.workflow.ContinuationEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineBuilder;
import org.springframework.statemachine.action.Action;

import java.util.EnumSet;

/**
 * 续写工作流状态机配置
 * 使用 Spring State Machine 4.0 API
 */
@Slf4j
@Configuration
public class ContinuationStateMachineConfig {

    @Bean
    public StateMachine<ContinuationState, ContinuationEvent> continuationStateMachine() throws Exception {
        StateMachineBuilder.Builder<ContinuationState, ContinuationEvent> builder =
                StateMachineBuilder.builder();

        // 配置状态
        builder.configureStates()
                .withStates()
                .initial(ContinuationState.START)
                .states(EnumSet.allOf(ContinuationState.class))
                .end(ContinuationState.COMPLETE)
                .end(ContinuationState.ERROR);

        // 配置转换
        builder.configureTransitions()
                // 使用 withExternal() 替代 from().on().to()
                .withExternal()
                    .source(ContinuationState.START)
                    .target(ContinuationState.ANALYZE_CONTEXT)
                    .event(ContinuationEvent.SUBMIT)
                    .action(contextAnalyzingAction())
                .and()
                .withExternal()
                    .source(ContinuationState.ANALYZE_CONTEXT)
                    .target(ContinuationState.RETRIEVE_KNOWLEDGE)
                    .event(ContinuationEvent.ANALYSIS_DONE)
                    .action(knowledgeRetrievalAction())
                .and()
                .withExternal()
                    .source(ContinuationState.RETRIEVE_KNOWLEDGE)
                    .target(ContinuationState.RETRIEVE_MARKET)
                    .event(ContinuationEvent.RETRIEVAL_DONE)
                .and()
                .withExternal()
                    .source(ContinuationState.RETRIEVE_MARKET)
                    .target(ContinuationState.ASSEMBLE_PROMPT)
                    .event(ContinuationEvent.RETRIEVAL_DONE)
                    .action(promptAssemblyAction())
                .and()
                .withExternal()
                    .source(ContinuationState.ASSEMBLE_PROMPT)
                    .target(ContinuationState.LLM_GENERATE)
                    .event(ContinuationEvent.PROMPT_READY)
                    .action(llmGenerationAction())
                .and()
                .withExternal()
                    .source(ContinuationState.LLM_GENERATE)
                    .target(ContinuationState.QUALITY_EVAL)
                    .event(ContinuationEvent.GENERATION_DONE)
                    .action(qualityEvalAction())
                .and()
                .withExternal()
                    .source(ContinuationState.QUALITY_EVAL)
                    .target(ContinuationState.COMPLETE)
                    .event(ContinuationEvent.EVAL_DONE)
                .and()
                // 错误转换
                .withExternal()
                    .source(ContinuationState.ANALYZE_CONTEXT)
                    .target(ContinuationState.ERROR)
                    .event(ContinuationEvent.ERROR)
                .and()
                .withExternal()
                    .source(ContinuationState.LLM_GENERATE)
                    .target(ContinuationState.ERROR)
                    .event(ContinuationEvent.ERROR);

        StateMachine<ContinuationState, ContinuationEvent> stateMachine = builder.build();
        return stateMachine;
    }

    // ==================== Actions ====================

    private Action<ContinuationState, ContinuationEvent> contextAnalyzingAction() {
        return context -> {
            log.info("[Workflow] Executing context analysis");
            context.getExtendedState().getVariables().put("analysisComplete", true);
        };
    }

    private Action<ContinuationState, ContinuationEvent> knowledgeRetrievalAction() {
        return context -> {
            log.info("[Workflow] Executing knowledge retrieval");
            context.getExtendedState().getVariables().put("knowledgeRetrievalComplete", true);
        };
    }

    private Action<ContinuationState, ContinuationEvent> promptAssemblyAction() {
        return context -> {
            log.info("[Workflow] Executing prompt assembly");
            context.getExtendedState().getVariables().put("promptReady", true);
        };
    }

    private Action<ContinuationState, ContinuationEvent> llmGenerationAction() {
        return context -> {
            log.info("[Workflow] Executing LLM generation");
            context.getExtendedState().getVariables().put("generationComplete", true);
        };
    }

    private Action<ContinuationState, ContinuationEvent> qualityEvalAction() {
        return context -> {
            log.info("[Workflow] Executing quality evaluation");
            context.getExtendedState().getVariables().put("evalComplete", true);
        };
    }
}
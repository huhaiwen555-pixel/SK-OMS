package com.skoms.quartz.util;

import java.util.Date;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.skoms.common.constant.Constants;
import com.skoms.common.constant.ScheduleConstants;
import com.skoms.common.utils.ExceptionUtil;
import com.skoms.common.utils.StringUtils;
import com.skoms.common.utils.bean.BeanUtils;
import com.skoms.common.utils.spring.SpringUtils;
import com.skoms.quartz.domain.SysJob;
import com.skoms.quartz.domain.SysJobLog;
import com.skoms.quartz.service.ISysJobLogService;

/**
 * 抽象quartz调用
 *
 * @author ruoyi
 */
public abstract class AbstractQuartzJob implements Job
{
    private static final Logger log = LoggerFactory.getLogger(AbstractQuartzJob.class);

    /**
     * 线程本地变量
     */
    private static ThreadLocal<Date> threadLocal = new ThreadLocal<>();

    @Override
    public void execute(JobExecutionContext context)
    {
        SysJob sysJob = new SysJob();
        BeanUtils.copyBeanProp(sysJob, context.getMergedJobDataMap().get(ScheduleConstants.TASK_PROPERTIES));
        Object result = null;
        try
        {
            before(context, sysJob);
            if (sysJob != null)
            {
                result = doExecute(context, sysJob);
            }
            after(context, sysJob, null, result);
        }
        catch (Exception e)
        {
            log.error("任务执行异常  - ：", e);
            after(context, sysJob, e, result);
        }
    }

    /**
     * 执行前
     *
     * @param context 工作执行上下文对象
     * @param sysJob 系统计划任务
     */
    protected void before(JobExecutionContext context, SysJob sysJob)
    {
        threadLocal.set(new Date());
    }

    /**
     * 执行后
     *
     * @param context 工作执行上下文对象
     * @param sysJob 系统计划任务
     * @param e 异常信息
     * @param result 方法执行结果
     */
    protected void after(JobExecutionContext context, SysJob sysJob, Exception e, Object result)
    {
        Date startTime = threadLocal.get();
        threadLocal.remove();

        final SysJobLog sysJobLog = new SysJobLog();
        sysJobLog.setJobName(sysJob.getJobName());
        sysJobLog.setJobGroup(sysJob.getJobGroup());
        sysJobLog.setInvokeTarget(sysJob.getInvokeTarget());
        sysJobLog.setStartTime(startTime);
        sysJobLog.setEndTime(new Date());
        long runMs = sysJobLog.getEndTime().getTime() - sysJobLog.getStartTime().getTime();
        
        // 构建日志信息，包含耗时和执行结果
        StringBuilder jobMessage = new StringBuilder();
        jobMessage.append(sysJobLog.getJobName()).append(" 总共耗时：").append(runMs).append("毫秒");
        
        if (e != null)
        {
            sysJobLog.setStatus(Constants.FAIL);
            String errorMsg = StringUtils.substring(ExceptionUtil.getExceptionMessage(e), 0, 2000);
            sysJobLog.setExceptionInfo(errorMsg);
            jobMessage.append("，执行失败");
        }
        else
        {
            sysJobLog.setStatus(Constants.SUCCESS);
            // 将执行结果添加到日志信息中
            if (result != null)
            {
                String resultStr = result.toString();
                if (resultStr.length() > 500)
                {
                    resultStr = StringUtils.substring(resultStr, 0, 500) + "...";
                }
                jobMessage.append("，执行结果：").append(resultStr);
            }
            else
            {
                jobMessage.append("，执行成功");
            }
        }
        
        sysJobLog.setJobMessage(jobMessage.toString());

        // 写入数据库当中
        SpringUtils.getBean(ISysJobLogService.class).addJobLog(sysJobLog);
    }

    /**
     * 执行方法，由子类重载
     *
     * @param context 工作执行上下文对象
     * @param sysJob 系统计划任务
     * @return 方法执行结果
     * @throws Exception 执行过程中的异常
     */
    protected abstract Object doExecute(JobExecutionContext context, SysJob sysJob) throws Exception;
}

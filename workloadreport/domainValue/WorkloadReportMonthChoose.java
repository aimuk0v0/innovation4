package com.ultra.uflow.extend.innovatev4.workloadreport.domainValue;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

import org.apache.commons.lang.StringUtils;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.constants.Constants;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.extend.innovate.extend.model.InnovateConfigRole;
import com.ultra.uflow.extend.innovate.extend.service.InnovateConfigRoleService;
import com.ultra.uflow.integration.pasm.dto.Staff;
import com.ultra.uflow.integration.pasm.service.UserCenterService;
import com.ultra.uflow.module.sys.model.DomainValue;

/**
 * 工作量上报，获取上报月份
 *
 * @author huangchunmiao
 */
public class WorkloadReportMonthChoose implements IFilterDomainValuesNew {

    private final UserCenterService userCenterService = (UserCenterService) Constants.WEB_APPLICATION_CONTEXT.getBean("userCenterService");
    private final InnovateConfigRoleService innovateConfigRoleService = (InnovateConfigRoleService) Constants.WEB_APPLICATION_CONTEXT.getBean("innovateConfigRoleService");


    @Override
    public List<DomainValue> filter(long processId, String value) {
        List<DomainValue> result = new ArrayList<DomainValue>();

        try {
			Calendar calendar = Calendar.getInstance();

            SimpleDateFormat format = new SimpleDateFormat("yyyy年MM月");
            //当前月份
            String nowdate = format.format(new Date());
			int year=calendar.get(Calendar.YEAR);
            //定义起始日期
            Date d1 = new SimpleDateFormat("yyyy年MM月").parse(year+"年01月");
            //定义结束日期  可以去当前月也可以手动写日期。
            Date d2 = new SimpleDateFormat("yyyy年MM月").parse(nowdate);
			//定义日期实例
            Calendar dd = Calendar.getInstance();
			//设置日期起始时间
            dd.setTime(d1);
			DomainValue domainValueOne = new DomainValue();
			domainValueOne.setValue(year+"年01月");
			domainValueOne.setWay(year+"年01月");
			domainValueOne.setValueMeaning(year+"年01月");
			domainValueOne.setValueOrder(0L);
			result.add(domainValueOne);
			//判断是否到结束日期
            while (dd.getTime().before(d2)) {
                //进行当前日期月份加1
                dd.add(Calendar.MONTH, 1);
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月");
				String str = sdf.format(dd.getTime());
				DomainValue domainValue = new DomainValue();
				domainValue.setValue(str);
				domainValue.setWay(str);
				domainValue.setValueMeaning(str);
				result.add(domainValue);
            }
        } catch (Exception e) {
            System.out.println("异常" + e.getMessage());
        }
		Collections.sort(result, new Comparator<DomainValue>() {

			@Override
			public int compare(DomainValue o1, DomainValue o2) {
				if (o1.getValue() != null && o2.getValue() != null) {
					return o2.getValue().compareTo(o1.getValue());
				}
				return -1;
			}
		});
        return result;
    }
	public static void main(String[] args) {
		//DateFormat df=new SimpleDateFormat("yyyy年MM月");
		//for(int i=0;i<12;i++) {
		//	Calendar calendar=Calendar.getInstance();
		//	calendar.add(Calendar.MONTH, i-0);
		//	String month=df.format(calendar.getTime());
		//	System.out.println(month);
		//}
		try {

			SimpleDateFormat format = new SimpleDateFormat("yyyy年MM月");
			//当前月份
			String nowdate = format.format(new Date());
			//定义起始日期
			Date d1 = new SimpleDateFormat("yyyy年MM月").parse("2024年01月");
			//定义结束日期  可以去当前月也可以手动写日期。
			Date d2 = new SimpleDateFormat("yyyy年MM月").parse(nowdate);

			Calendar dd = Calendar.getInstance();//定义日期实例

			dd.setTime(d1);//设置日期起始时间

			while (dd.getTime().before(d2)) {//判断是否到结束日期

				SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月");

				String str = sdf.format(dd.getTime());

				System.out.println(str+"111");//输出日期结果

				dd.add(Calendar.MONTH, 1);//进行当前日期月份加1

			}
			System.out.println(nowdate+"2");//输出日期结果

		} catch (Exception e) {
			System.out.println("异常" + e.getMessage());
		}
	}

}

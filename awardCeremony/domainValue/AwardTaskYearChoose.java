package com.ultra.uflow.extend.innovatev4.awardCeremony.domainValue;

import com.ultra.uflow.NotLoginException;
import com.ultra.uflow.extend.domainvalue.IFilterDomainValuesNew;
import com.ultra.uflow.module.sys.model.DomainValue;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * <p>
 * Description:
 * </p>
 *
 * @author liZhiRong
 */
public class AwardTaskYearChoose implements IFilterDomainValuesNew {
    @Override
    public List<DomainValue> filter(long processId, String value) throws NotLoginException {
        List<DomainValue> result = new ArrayList<DomainValue>();
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        System.out.println("Current Year: " + currentYear);
        for (int i = -5; i <= 5; i++) {
            DomainValue domainValue = new DomainValue();
            int tem = (currentYear+i);
            domainValue.setValue(String.valueOf(tem));
            domainValue.setWay(String.valueOf(tem));
            domainValue.setValueMeaning(String.valueOf(tem));
            result.add(domainValue);
        }
        return result;
    }
}

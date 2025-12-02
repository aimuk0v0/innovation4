package com.ultra.uflow.extend.innovatev4.importExcel.util;

import org.springframework.web.multipart.commons.CommonsMultipartResolver;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public class MyMultipartResolver extends CommonsMultipartResolver {
    private List<String> excludeUrls;

    public void setExcludeUrls(List<String> excludeUrls) {
        this.excludeUrls = excludeUrls;
    }

    public List<String> getExcludeUrls() {
        return excludeUrls;
    }

    /**
     * 这里是处理Multipart http的方法。如果这个返回值为true,那么Multipart http body就会MyMultipartResolver 消耗掉.如果这里返回false
     * 那么就会交给后面的自己写的处理函数处理例如刚才ServletFileUpload 所在的函数
     *
     * @see CommonsMultipartResolver#isMultipart(HttpServletRequest)
     */
    @Override
    public boolean isMultipart(HttpServletRequest request) {
        for (String url : excludeUrls) {
            if (request.getRequestURI().contains(url)) {
                return super.isMultipart(request);
            }
        }
        return false;
    }
}

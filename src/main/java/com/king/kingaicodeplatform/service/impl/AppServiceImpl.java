package com.king.kingaicodeplatform.service.impl;

import com.mybatisflex.spring.service.impl.ServiceImpl;
import com.king.kingaicodeplatform.model.entity.App;
import com.king.kingaicodeplatform.mapper.AppMapper;
import com.king.kingaicodeplatform.service.AppService;
import org.springframework.stereotype.Service;

/**
 * 应用 服务层实现。
 *
 * @author <a href="https://github.com/likingpi">程序员鱼皮</a>
 */
@Service
public class AppServiceImpl extends ServiceImpl<AppMapper, App>  implements AppService{

}

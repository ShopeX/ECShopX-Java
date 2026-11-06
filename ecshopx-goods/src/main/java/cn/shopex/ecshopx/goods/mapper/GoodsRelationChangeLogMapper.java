package cn.shopex.ecshopx.goods.mapper;

import cn.shopex.ecshopx.goods.domain.GoodsRelationChangeLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/** 商品关系变更日志 Mapper（ECX-10832 / F-209/210/211 共用审计）。 */
@Mapper
public interface GoodsRelationChangeLogMapper extends BaseMapper<GoodsRelationChangeLog> {
}

package cn.shopex.ecshopx.goods.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface GoodsPresaleLimitReservationMapper extends com.baomidou.mybatisplus.core.mapper.BaseMapper<cn.shopex.ecshopx.goods.domain.GoodsPresaleLimitReservation> {

	@Select("""
			SELECT COALESCE(SUM(qty), 0)
			FROM goods_presale_limit_reservation
			WHERE company_id = #{companyId}
			  AND user_id = #{userId}
			  AND goods_id = #{goodsId}
			  AND status IN ('RESERVED', 'CONSUMED')
			""")
	long sumActiveQty(@Param("companyId") long companyId, @Param("userId") long userId, @Param("goodsId") long goodsId);

	@Select("SELECT GET_LOCK(#{lockName}, #{timeoutSec})")
	Integer acquireNamedLock(@Param("lockName") String lockName, @Param("timeoutSec") int timeoutSec);

	@Select("SELECT RELEASE_LOCK(#{lockName})")
	Integer releaseNamedLock(@Param("lockName") String lockName);
}
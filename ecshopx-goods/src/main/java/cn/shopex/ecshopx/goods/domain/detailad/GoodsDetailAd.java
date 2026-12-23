/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.domain.detailad;

import cn.shopex.ecshopx.common.mybatis.metadata.MpField;
import cn.shopex.ecshopx.common.mybatis.metadata.MpId;
import cn.shopex.ecshopx.common.mybatis.metadata.MpIndex;
import cn.shopex.ecshopx.common.mybatis.metadata.MpTable;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

@Data
@MpTable(
		value = "goods_detail_ad",
		comment = "商品详情广告",
		indexes = {
			@MpIndex(
					name = "ix_goods_detail_ad_company_status_sort",
					columns = {"company_id", "status", "sort", "id"}),
			@MpIndex(
					name = "ix_goods_detail_ad_company_position",
					columns = {"company_id", "position", "status"})
		})
public class GoodsDetailAd {

	@MpId(value = "id", type = IdType.AUTO, columnType = "bigint", comment = "广告ID")
	private Long id;

	@MpField(value = "company_id", columnType = "bigint", comment = "公司ID")
	private Long companyId;

	@MpField(value = "name", columnType = "string", length = 100, comment = "广告名称")
	private String name;

	@MpField(
			value = "position",
			columnType = "string",
			length = 30,
			comment = "展示广告位：naverpay_top=Naverpay上方，buy_button_top=购买按钮上方")
	private String position;

	@MpField(value = "image_url", columnType = "string", length = 500, comment = "广告图片地址")
	private String imageUrl;

	@MpField(value = "link", columnType = "text", nullable = true, comment = "广告链接(字符串或链接配置JSON)")
	private String link;

	@MpField(value = "start_time", columnType = "bigint", nullable = true, comment = "有效期开始时间(秒，空=不限)")
	private Long startTime;

	@MpField(value = "end_time", columnType = "bigint", nullable = true, comment = "有效期结束时间(秒，空=不限)")
	private Long endTime;

	@MpField(
			value = "goods_scope",
			columnType = "smallint",
			comment = "商品范围：0全部商品，1指定商品",
			defaultValue = "0")
	private Integer goodsScope;

	@MpField(value = "sort", columnType = "integer", comment = "排序(越大越靠前)", defaultValue = "0")
	private Integer sort;

	@MpField(
			value = "status",
			columnType = "smallint",
			comment = "状态：0待发布，1已发布，2已下架",
			defaultValue = "0")
	private Integer status;

	@MpField(value = "created", columnType = "integer", comment = "创建时间(秒)")
	private Integer created;

	@MpField(value = "updated", columnType = "integer", nullable = true, comment = "更新时间(秒)")
	private Integer updated;
}

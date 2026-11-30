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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新微信门店成功信封，对应
 * {@code ApiResult.ok(WxShopsUpdateService.toWxShopUpdateRowMap(wx))}（:340-373）：
 * data 恒 28 键（更新后实体回显）。注意与详情接口差异：pic_list/qualification_list 为
 * **存储 JSON 字符串原样**（非解析结果）；无 errmsg/audit_id/resource_name/qqmapimg；
 * is_open 归一（null/false → true）；is_domestic/is_direct_store null → 1；
 * updated 为服务端当前秒；续费通过时 expired_at 为资源包过期时间。
 */
@Schema(name = "CompanysWxShopsUpdateSuccessEnvelope")
public class CompanysWxShopsUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后门店回显（恒 28 键）")
	public CompanysWxShopsUpdateDataDoc data;

	@Schema(name = "CompanysWxShopsUpdateData", description = "更新后实体回显（恒 28 键，顺序即服务插入顺序）")
	public static class CompanysWxShopsUpdateDataDoc {

		@Schema(description = "微信门店自增 id", example = "101")
		public Long wx_shop_id;

		@Schema(description = "腾讯地图位置点 id（可 null）", example = "1234567890")
		public String map_poi_id;

		@Schema(description = "门店名称", example = "示例门店")
		public String store_name;

		@Schema(description = "微信门店 poi_id（可 null）", example = "123456789")
		public String poi_id;

		@Schema(description = "经度（字符串，可 null）", example = "121.473701")
		public String lng;

		@Schema(description = "纬度（字符串，可 null）", example = "31.230416")
		public String lat;

		@Schema(description = "门店地址", example = "上海市黄浦区示例路100号")
		public String address;

		@Schema(description = "腾讯地图门店类目（可 null）", example = "生活服务")
		public String category;

		@Schema(description = "门店图片（**存储 JSON 字符串原样**，非解析数组）",
				example = "[\"https://example.com/shop-1.jpg\"]")
		public String pic_list;

		@Schema(description = "客服电话", example = "021-12345678")
		public String contract_phone;

		@Schema(description = "营业时间（归一 \"HH:mm - HH:mm\"）", example = "09:00 - 21:00")
		public String hour;

		@Schema(description = "主体类型（1 公众号主体 / 2 相关主体 / 3 无主体）", example = "3")
		public Integer add_type;

		@Schema(description = "经营资质证件号（可 null）", example = "")
		public String credential;

		@Schema(description = "经营资质名称（可 null）", example = "")
		public String company_name;

		@Schema(description = "相关证明材料（**存储字符串原样**：字符串原样/其他类型 JSON 序列化；可 null）",
				example = "[\"https://example.com/qualification-1.jpg\"]")
		public String qualification_list;

		@Schema(description = "卡券 id（可 null）", example = "")
		public String card_id;

		@Schema(description = "审核状态（1 审核成功 / 2 审核中 / 3 审核失败 / 4 管理员拒绝 / 5 无需审核）", example = "5")
		public Integer status;

		@Schema(description = "公司 id（更新时强制置为 JWT company_id）", example = "100")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒，服务端当前时间）", example = "1700086400")
		public Integer updated;

		@Schema(description = "资源包过期时间（Unix 秒，可 null；续费通过时为资源包过期时间）", example = "4701945600")
		public Long expired_at;

		@Schema(description = "资源包 id（可 null）", example = "5")
		public Long resource_id;

		@Schema(description = "是否国内（null 归 1；更新接口不读取 is_domestic 入参）", example = "1")
		public Integer is_domestic;

		@Schema(description = "门店所属店铺 id（库默认 0；更新接口不修改）", example = "0")
		public Long distributor_id;

		@Schema(description = "是否营业（回显归一：null/false → true，其余原值）", example = "true")
		public Boolean is_open;

		@Schema(description = "国家（可 null）", example = "中国")
		public String country;

		@Schema(description = "城市（可 null）", example = "上海")
		public String city;

		@Schema(description = "是否直营（null 归 1；入参缺失/falsy 置 1，truthy 枚举 1/2）", example = "1")
		public Integer is_direct_store;
	}
}
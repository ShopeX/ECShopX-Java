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
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取单个微信门店详情成功信封。
 * 证据：{@code ShopsController.getWxShopsDetail}（:270-322）+
 * {@code WxShopsDetailService.getWxShopsDetail}（:53-121）。
 * data 两形态：
 * 1) JWT shop_ids 白名单非空且路径 id 不在其中（含非整数）→ **ApiResult.ok([])（空数组，成功非错误）**；
 * 2) 详情对象：恒 30 键 + 条件 resource_name（资源包有效：resource_id&gt;0 且 expired_at&gt;当前秒，
 *    资源包行缺失 → 422；无有效资源包时 resource_id 被覆盖为 null）。
 * 行不存在 → 仅 {resource_id:null} → 控制器 company_id 缺失 → 422（不会成功返回）。
 * company_id 缺失/不可解析/与 JWT 不一致 → 422「获取门店信息有误，请确认您的门店的ID.」。
 */
@Schema(name = "CompanysWxShopsDetailGetSuccessEnvelope")
public class CompanysWxShopsDetailGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "详情对象（CompanysWxShopsDetailGetData）或 []（JWT shop_ids 白名单拦截，成功形态）",
			oneOf = {CompanysWxShopsDetailGetDataDoc.class, CompanysWxShopsDetailEmptyArrayDoc.class})
	public Object data;

	@Schema(
			name = "CompanysWxShopsDetailGetData",
			description = "微信门店详情（恒 30 键 + 条件 resource_name；键顺序即服务 LinkedHashMap 插入顺序）")
	public static class CompanysWxShopsDetailGetDataDoc {

		@Schema(description = "微信门店自增 id", example = "101")
		public Long wx_shop_id;

		@Schema(description = "腾讯地图位置点 id（search_map_poi 的 sosomap_poi_uid；可 null）", example = "1234567890")
		public String map_poi_id;

		@Schema(description = "腾讯地图门店名称（可 null）", example = "示例门店")
		public String store_name;

		@Schema(description = "微信门店 poi_id（可 null）", example = "123456789")
		public String poi_id;

		@Schema(description = "经度（字符串，可 null）", example = "121.473701")
		public String lng;

		@Schema(description = "纬度（字符串，可 null）", example = "31.230416")
		public String lat;

		@Schema(description = "腾讯地图门店地址", example = "上海市黄浦区示例路100号")
		public String address;

		@Schema(description = "腾讯地图门店类目（可 null）", example = "生活服务")
		public String category;

		@Schema(
				description = "门店图片（pic_list JSON 解析结果透传，通常为数组；空白 → null；解析失败 → []）",
				example = "[\"https://example.com/shop-1.jpg\"]")
		public Object pic_list;

		@Schema(description = "联系电话", example = "021-12345678")
		public String contract_phone;

		@Schema(description = "门店所属店铺 id（库默认 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "营业时间（格式 HH:mm-HH:mm）", example = "09:00-21:00")
		public String hour;

		@Schema(description = "主体类型（1 公众号主体 / 2 相关主体 / 3 无主体；库默认 3）", example = "3")
		public Integer add_type;

		@Schema(description = "经营资质证件号（可 null）", example = "")
		public String credential;

		@Schema(description = "主体名字/临时素材 mediaid（复用公众号主体时为空；可 null）", example = "")
		public String company_name;

		@Schema(description = "相关证明材料临时素材 mediaid（可 null）", example = "")
		public String qualification_list;

		@Schema(description = "卡券 id（可 null）", example = "")
		public String card_id;

		@Schema(description = "审核状态（1 审核成功 / 2 审核中 / 3 审核失败 / 4 管理员拒绝 / 5 无需审核；库默认 5）",
				example = "5")
		public Integer status;

		@Schema(description = "审核失败原因（可 null）", example = "")
		public String errmsg;

		@Schema(description = "公司 id（控制器据此校验归属，不一致 → 422）", example = "100")
		public Long company_id;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "资源包 id（可 null；**无有效资源包（id≤0/过期/缺失）时被覆盖为 null**）", example = "0")
		public Long resource_id;

		@Schema(description = "资源包过期时间（Unix 秒，可 null）", example = "4701945600")
		public Long expired_at;

		@Schema(description = "是否国内（null/0 归 1，其余原值透传）", example = "1")
		public Integer is_domestic;

		@Schema(description = "国家（可 null）", example = "中国")
		public String country;

		@Schema(description = "城市（可 null）", example = "上海")
		public String city;

		@Schema(description = "是否直营（null/0 归 1，其余原值透传）", example = "1")
		public Integer is_direct_store;

		@Schema(description = "是否营业（归一后**恒 true**：仅 Boolean.TRUE 保留，其余一律置 true）", example = "true")
		public Boolean is_open;

		@Schema(
				description = "腾讯地图静态图 URL（服务端拼接：lat,lng + common.qqmap-key，缺省空 key；"
						+ "size=500x249&zoom=16）",
				example =
						"http://apis.map.qq.com/ws/staticmap/v2/?key=&size=500x249&zoom=16"
								+ "&center=31.230416,121.473701&markers=color:blue|label:A|31.230416,121.473701")
		public String qqmapimg;

		@Schema(description = "资源包名称（**仅资源包有效时出现**：resource_id>0 且 expired_at>当前秒；"
				+ "资源包行缺失 → 422）", example = "门店资源包")
		public String resource_name;
	}

	@Schema(
			name = "CompanysWxShopsDetailEmptyArray",
			description = "白名单拦截空数组形态：**恒 []**（JWT shop_ids 白名单非空且路径 id 不在其中，"
					+ "含路径非整数；HTTP 200 成功，非错误）")
	public static class CompanysWxShopsDetailEmptyArrayDoc extends ArrayList<Object> {

		private static final long serialVersionUID = 1L;
	}
}
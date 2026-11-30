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
 * 仅 OpenAPI 文档；更新微信门店请求体（{@code @FlexibleBody Map}，query 首个非空白值 + body 覆盖）。
 * 证据：{@code ShopsController.updateWxShops}（:625-637）→
 * {@code WxShopsUpdateService.updateWxShops}（:69-200）及字段更新（:202-275）、
 * is_direct_store/is_open（:302-318）、pic_list 归一（:415-456）、hour（:482-526）、
 * add_type（:528-547）、qualification_list（:549-572）、toBooleanLoose（:574-592）。
 * 必填（null/空白串 → 422）：store_name/address/pic_list/contract_phone/hour/add_type；
 * add_type=2 追加必填 company_name/qualification_list。
 * 可选键仅 containsKey 且 truthy（非 null/false/0/"0"/空容器）时更新实体；其余键忽略。
 * resource_id 携带且现资源包缺失/过期 → 续费校验（公司归属/未过期/余量>0），成功覆盖 expired_at。
 */
@Schema(
		name = "CompanysWxShopsUpdateBody",
		description = "更新微信门店请求体（必填 6 键 + add_type=2 条件 2 键 + 可选 truthy 更新键；"
				+ "query 与 body 同名键 body 优先；未列键忽略）")
public class CompanysWxShopsUpdateBodyDoc {

	@Schema(description = "门店名称（**必填**，null/空白 → 请填写门店名称；trim 存储）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "示例门店")
	public Object store_name;

	@Schema(description = "门店地址（**必填**，null/空白 → 请填写门店经纬度；trim 存储）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "上海市黄浦区示例路100号")
	public Object address;

	@Schema(
			description = "门店图片（**必填**：非空数组或 JSON 数组字符串，元素 toString 后须 http/https 带 host；"
					+ "缺失/空 → 请上传门店图片；非法 URL → 门店图片必填且要微信返回的正确图片地址.；归一为字符串数组 JSON 存储）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[\"https://example.com/shop-1.jpg\"]")
	public Object pic_list;

	@Schema(
			description = "客服电话（**必填**；正则 ^\\d{3,4}-?\\d{7,8}(-?\\d{2,6})?$；"
					+ "缺失 → 请填写客服电话；不匹配 → 客服电话格式错误）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "021-12345678")
	public Object contract_phone;

	@Schema(
			description = "营业时间（**必填**：长度 2 的数组 [开始,结束]；元素支持日期表达式/H:mm/HH:mm/k:mm/"
					+ "ISO 带时区串，归一为 \"HH:mm - HH:mm\" 存储；缺失/非二元/解析失败 → 请选择营业时间）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "[\"09:00\",\"21:00\"]")
	public Object hour;

	@Schema(
			description = "经营资质主体（**必填**，枚举 1 公众号主体 / 2 相关主体 / 3 无主体；"
					+ "缺失/非枚举 → 请选择经营资质主体；=2 时 company_name/qualification_list 追加必填）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "3")
	public Object add_type;

	@Schema(
			description = "经营资质名称（add_type=2 **必填** → 请填写经营资质名称；非空时 trim 长度 ≤30 →"
					+ " 经营资质名称长度超过限制；truthy 时更新）",
			example = "示例经营主体")
	public Object company_name;

	@Schema(
			description = "相关证明材料（add_type=2 **必填**：非空串/非空数组 → 否则 请上传相关证明材料；"
					+ "truthy 时存储：字符串原样，其他类型 JSON 序列化）",
			example = "[\"https://example.com/qualification-1.jpg\"]")
	public Object qualification_list;

	@Schema(description = "经营资质证件号（可选；非空时 trim 长度 ≤30 → 经营资质证件号长度超过限制；truthy 时更新）",
			example = "91310000MA1FL0XXXX")
	public Object credential;

	@Schema(description = "腾讯地图位置点 id（可选；truthy 时 trim 更新）", example = "1234567890")
	public Object map_poi_id;

	@Schema(description = "微信门店 poi_id（可选；truthy 时 trim 更新）", example = "123456789")
	public Object poi_id;

	@Schema(description = "经度（可选；truthy 时 trim 更新）", example = "121.473701")
	public Object lng;

	@Schema(description = "纬度（可选；truthy 时 trim 更新）", example = "31.230416")
	public Object lat;

	@Schema(description = "腾讯地图门店类目（可选；truthy 时 trim 更新）", example = "生活服务")
	public Object category;

	@Schema(description = "卡券 id（可选；truthy 时 trim 更新）", example = "")
	public Object card_id;

	@Schema(description = "审核状态（可选；truthy 时按整数解析：1 审核成功 / 2 审核中 / 3 审核失败 / 4 管理员拒绝 /"
			+ " 5 无需审核；非整数 → Invalid status）", example = "5")
	public Object status;

	@Schema(description = "审核失败原因（可选；truthy 时 trim 更新）", example = "")
	public Object errmsg;

	@Schema(description = "微信审核 id（可选；truthy 时 trim 更新）", example = "")
	public Object audit_id;

	@Schema(
			description = "资源包 id（可选；truthy 时按 long 解析更新，非数值 → 参数类型错误；"
					+ "携带非 null 且现资源包缺失/过期 → 续费校验：非数值 → 资源包ID格式错误；"
					+ "资源包不存在/越公司/过期/余量≤0 → resource_id={rid}的资源包不可用！；通过则 expired_at 覆盖为资源包过期时间）",
			example = "5")
	public Object resource_id;

	@Schema(description = "资源包过期时间（可选；Unix 秒，truthy 时按 long 解析更新，非数值 → 参数类型错误；"
			+ "续费通过时被资源包过期时间覆盖）", example = "4701945600")
	public Object expired_at;

	@Schema(description = "国家（可选；truthy 时 trim 更新）", example = "中国")
	public Object country;

	@Schema(description = "城市（可选；truthy 时 trim 更新）", example = "上海")
	public Object city;

	@Schema(description = "是否直营（可选；缺失/falsy → 置 1；truthy 时枚举 1/2，其余 → Invalid api param is_direct_store）",
			example = "1")
	public Object is_direct_store;

	@Schema(
			description = "是否营业（可选；缺失 → 置 true；宽松布尔：Boolean 原样 / Number 非 0 /"
					+ " \"1\"/\"true\"/\"yes\" 忽略大小写 → true；\"0\"/\"false\"/\"no\"/空白 → false；其余按 truthy）",
			example = "true")
	public Object is_open;
}
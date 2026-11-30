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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺售后地址详情行（DistributorAftersalesAddressReadService.getDistributorAfterSalesAddressDetail:523-545 →
 * toAddressApiRow:552-577）。23 固定键（toAddressApiRow 22 键 + logo；name 覆盖为店铺名、logo 取店铺 logo）
 * + 条件 *_lang（applyLangMaps 对 name/contact/logo/province/city/area/address/introduce 存在译文时追加 {field}_lang 映射）。
 * contact/mobile 解密返回；regions_id/regions 原样存储文本；lng/lat 字符串。类型证据：DistributorAftersalesAddress 域。
 */
@Schema(name = "DistributionAftersalesAddressDetailRow", description = "店铺售后地址详情行（23 固定键 + 条件 *_lang）")
public class DistributionAftersalesAddressDetailRowDoc {

	@Schema(description = "售后地址 ID", example = "1")
	public Long address_id;

	@Schema(description = "店铺（分销员）ID", example = "1")
	public Long distributor_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "省", example = "广东")
	public String province;

	@Schema(description = "市", example = "深圳")
	public String city;

	@Schema(description = "区/县", example = "南山区")
	public String area;

	@Schema(description = "地区 ID（原样存储文本/JSON）", example = "[1,2,3]")
	public String regions_id;

	@Schema(description = "地区名（原样存储文本/JSON）", example = "[\"广东\",\"深圳\",\"南山区\"]")
	public String regions;

	@Schema(description = "详细地址", example = "示例路 1 号")
	public String address;

	@Schema(description = "纬度（字符串，可空）", nullable = true, example = "22.5")
	public String lng;

	@Schema(description = "经度（字符串，可空）", nullable = true, example = "113.9")
	public String lat;

	@Schema(description = "联系人（解密返回）", example = "张三")
	public String contact;

	@Schema(description = "联系人手机号（解密返回）", example = "13800000000")
	public String mobile;

	@Schema(description = "邮政编码（可空）", nullable = true, example = "518000")
	public Integer post_code;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Long created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Long updated;

	@Schema(description = "默认地址（1 是 / 2 否）", example = "2")
	public Integer is_default;

	@Schema(description = "商户 ID", example = "0")
	public Long merchant_id;

	@Schema(description = "店铺名（覆盖为关联店铺 name；缺省 \"\"）", example = "示例店铺")
	public String name;

	@Schema(description = "营业时间（可空）", nullable = true, example = "09:00-18:00")
	public String hours;

	@Schema(description = "退货方式：logistics 寄回 / offline 到店退", example = "logistics")
	public String return_type;

	@Schema(description = "供应商 ID", example = "0")
	public Integer supplier_id;

	@Schema(description = "店铺 logo（取关联店铺 logo；缺省 \"\"）", example = "https://cdn.example.com/logo.png")
	public String logo;

	@Schema(description = "name 多语言映射 {langKey: 译文}（仅存在译文时出现，如 {\"en-US\":\"Shop\"}）")
	public Object name_lang;

	@Schema(description = "contact 多语言映射 {langKey: 译文}（仅存在译文时出现）")
	public Object contact_lang;

	@Schema(description = "logo 多语言映射 {langKey: 译文}（仅存在译文时出现）")
	public Object logo_lang;

	@Schema(description = "province 多语言映射 {langKey: 译文}（仅存在译文时出现）")
	public Object province_lang;

	@Schema(description = "city 多语言映射 {langKey: 译文}（仅存在译文时出现）")
	public Object city_lang;

	@Schema(description = "area 多语言映射 {langKey: 译文}（仅存在译文时出现）")
	public Object area_lang;

	@Schema(description = "address 多语言映射 {langKey: 译文}（仅存在译文时出现）")
	public Object address_lang;

	@Schema(description = "introduce 多语言映射 {langKey: 译文}（仅存在译文时出现）")
	public Object introduce_lang;
}
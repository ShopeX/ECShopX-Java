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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；附近退货点行（selectOfflineNear offlineNearColumnsBase 22 列，return_type 恒 offline + 条件 distance + 条件 *_lang 6 种）。
 * contact/mobile 解密明文；语言表命中主字段覆盖 + {field}_lang 追加。**distance 仅 lng/lat 均传且非 0 时出现**（SQL haversine 公里，distance ASC；否则 created DESC 无此键）。
 */
@Schema(name = "DistributionNearAftersalesRow", description = "附近退货点行（22 固定键 + 条件 distance/*_lang）")
public class DistributionNearAftersalesRowDoc {

	@Schema(description = "售后地址 id（自增，DESC 排序键）", example = "5")
	public Long address_id;

	@Schema(description = "店铺 id", example = "1")
	public Long distributor_id;

	@Schema(description = "企业 id", example = "11")
	public Long company_id;

	@Schema(description = "省（语言表命中时被译文覆盖）", example = "上海市")
	public String province;

	@Schema(description = "市（语言覆盖同上）", example = "上海市")
	public String city;

	@Schema(description = "区/县（语言覆盖同上）", example = "浦东新区")
	public String area;

	@Schema(description = "区域 id JSON 列（**存储字符串原样**，含字面 []；可 null）", nullable = true)
	public String regions_id;

	@Schema(description = "区域名 JSON 列（字符串原样；可 null）", nullable = true)
	public String regions;

	@Schema(description = "详细地址（语言覆盖同上）", example = "世纪大道100号")
	public String address;

	@Schema(description = "经度（字符串，可 null）", example = "121.47")
	public String lng;

	@Schema(description = "纬度（字符串，可 null）", example = "31.23")
	public String lat;

	@Schema(description = "联系人（**解密明文**；语言覆盖同上）", example = "张三")
	public String contact;

	@Schema(description = "手机号（**解密明文**）", example = "13800138000")
	public String mobile;

	@Schema(description = "邮政编码（可 null）", example = "200120")
	public Integer post_code;

	@Schema(description = "创建时间（秒）", example = "1767225600")
	public Long created;

	@Schema(description = "更新时间（秒）", example = "1767225600")
	public Long updated;

	@Schema(description = "默认地址（1 是 / 2 不是，缺省 2）", example = "1")
	public Integer is_default;

	@Schema(description = "商户 id（缺省 0）", example = "0")
	public Long merchant_id;

	@Schema(description = "退货点名称（可 null；语言覆盖同上）", example = "浦东退货点")
	public String name;

	@Schema(description = "营业时间（可 null）", example = "09:00-18:00")
	public String hours;

	@Schema(description = "退货方式（本端点恒 offline）", example = "offline")
	public String return_type;

	@Schema(description = "供应商 id（缺省 0）", example = "0")
	public Integer supplier_id;

	@Schema(description = "name 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object name_lang;

	@Schema(description = "contact 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object contact_lang;

	@Schema(description = "province 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object province_lang;

	@Schema(description = "city 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object city_lang;

	@Schema(description = "area 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object area_lang;

	@Schema(description = "address 多语言映射 {langKey: 译文}（仅语言表有非空译文时出现）")
	public Object address_lang;
	@Schema(description = "距离（公里，haversine；仅 lng/lat 均传且非 0 时出现，此时按 distance ASC 排序）", example = "1.25")
	public Double distance;
}

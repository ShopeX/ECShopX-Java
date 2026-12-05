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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 门店详情 data（**行不存在 → {resource_id:null,base_setting:{logo:空串,intro:空串}} 仍成功**；命中 → 30 键 + resource_name 条件键 + base_setting 恒写入 = 32 键上限）。
 */
@Schema(name = "CompanysH5WxShopsDetailData")
public class CompanysH5WxShopsDetailDataDoc {

	@Schema(description = "门店 id", nullable = true)
	public Object wx_shop_id;

	@Schema(description = "地图 poi id", nullable = true)
	public Object map_poi_id;

	@Schema(description = "门店名", nullable = true)
	public Object store_name;

	@Schema(description = "poi id", nullable = true)
	public Object poi_id;

	@Schema(description = "经度", nullable = true)
	public Object lng;

	@Schema(description = "纬度", nullable = true)
	public Object lat;

	@Schema(description = "地址", nullable = true)
	public Object address;

	@Schema(description = "类目", nullable = true)
	public Object category;

	@Schema(description = "图片列表（JSON 解析；空白 → null；非法 → []）", nullable = true)
	public Object pic_list;

	@Schema(description = "联系电话", nullable = true)
	public Object contract_phone;

	@Schema(description = "店铺 id", nullable = true)
	public Object distributor_id;

	@Schema(description = "营业时间", nullable = true)
	public Object hour;

	@Schema(description = "添加类型", nullable = true)
	public Object add_type;

	@Schema(description = "凭证", nullable = true)
	public Object credential;

	@Schema(description = "公司名", nullable = true)
	public Object company_name;

	@Schema(description = "资质列表", nullable = true)
	public Object qualification_list;

	@Schema(description = "卡券 id", nullable = true)
	public Object card_id;

	@Schema(description = "状态", nullable = true)
	public Object status;

	@Schema(description = "错误信息", nullable = true)
	public Object errmsg;

	@Schema(description = "公司 id", nullable = true)
	public Object company_id;

	@Schema(description = "创建时间", nullable = true)
	public Object created;

	@Schema(description = "更新时间", nullable = true)
	public Object updated;

	@Schema(description = "资源包 id（**无有效资源包 → 覆盖 null**）", nullable = true)
	public Object resource_id;

	@Schema(description = "过期时间秒", nullable = true)
	public Object expired_at;

	@Schema(description = "国内标记（null/0 → 1）", nullable = true)
	public Object is_domestic;

	@Schema(description = "国家", nullable = true)
	public Object country;

	@Schema(description = "城市", nullable = true)
	public Object city;

	@Schema(description = "直营标记（null/0 → 1）", nullable = true)
	public Object is_direct_store;

	@Schema(description = "营业标记（非 true → true）", nullable = true)
	public Object is_open;

	@Schema(description = "腾讯地图静态图 URL（lat/lng 拼接）", nullable = true)
	public Object qqmapimg;

	@Schema(description = "资源包名（**条件键：resource_id>0 且未过期**；资源包行缺失 → 422）", nullable = true)
	public String resource_name;

	@Schema(description = "基础配置（恒写入；三形态：company_id falsy → {logo:空串,intro:空串}；非 zh-CN 语言切片空且 loaded 非空 → []；否则 admin 同款设置对象〔含 company_name 等〕）", example = "{\"logo\":\"\",\"intro\":\"\"}")
	public Object base_setting;
}

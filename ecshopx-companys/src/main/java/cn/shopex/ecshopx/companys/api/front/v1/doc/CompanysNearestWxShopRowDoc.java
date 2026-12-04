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
 * 仅 OpenAPI 文档；最近门店行（32 键：**30 驼峰列 + picList〔JSON 解析〕+ is_valid**；坐标分支追加 distance/distance_show/distance_unit = 35 键）。
 */
@Schema(name = "CompanysNearestWxShopRow")
public class CompanysNearestWxShopRowDoc {

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object wxShopId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object mapPoiId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object storeName;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object poiId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object lng;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object lat;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object address;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object category;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object distributorId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object contractPhone;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object hour;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object addType;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object credential;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object companyName;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object qualificationList;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object cardId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object status;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object errmsg;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object companyId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object auditId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object resourceId;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object expiredAt;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object isDefault;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object country;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object city;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object isDomestic;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object isDirectStore;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object isOpen;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object created;

	@Schema(description = "wx_shops 列原值（**驼峰键**；可 null）", nullable = true)
	public Object updated;

	@Schema(description = "图片列表（JSON 解析；空白 → null；非法 → []）", nullable = true)
	public Object picList;

	@Schema(description = "是否有效（expiredAt ≥ now）", example = "true")
	public Boolean is_valid;

	@Schema(description = "距离米（**条件键：坐标分支**；平面近似距离四舍五入）", example = "500")
	public Long distance;

	@Schema(description = "展示距离（**条件键：坐标分支**；>1000m → km 保留 1 位；否则米整数）", example = "500")
	public Object distance_show;

	@Schema(description = "距离单位（**条件键：坐标分支**；m/km）", example = "m")
	public String distance_unit;
}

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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；shopList 元素（wxShopToMap，恒 30 键，驼峰）。类型证据 WxShops 域。
 * picList DB JSON 解析（非法 → null）；is_valid=expired_at null/≥now；isOpen null/true → 1。
 */
@Schema(name = "SalespersonShopsGetinfoWxShop")
public class SalespersonShopsGetinfoWxShopDoc {

	@Schema(description = "微信门店 ID", example = "101")
	public Long wxShopId;

	@Schema(description = "地图 POI ID", example = "")
	public String mapPoiId;

	@Schema(description = "门店名", example = "示例门店")
	public String storeName;

	@Schema(description = "POI ID", example = "")
	public String poiId;

	@Schema(description = "经度", example = "")
	public String lng;

	@Schema(description = "纬度", example = "")
	public String lat;

	@Schema(description = "地址", example = "示例路 1 号")
	public String address;

	@Schema(description = "类目", example = "")
	public String category;

	@Schema(description = "联系电话", example = "")
	public String contractPhone;

	@Schema(description = "营业时段", example = "09:00-18:00")
	public String hour;

	@Schema(description = "添加方式（缺省 3）", example = "3")
	public Integer addType;

	@Schema(description = "资质凭据", example = "null")
	public String credential;

	@Schema(description = "公司名", example = "null")
	public String companyName;

	@Schema(description = "资质列表（DB 字符串原样）", example = "null")
	public String qualificationList;

	@Schema(description = "卡券 ID", example = "null")
	public String cardId;

	@Schema(description = "状态（缺省 5）", example = "5")
	public Integer status;

	@Schema(description = "错误信息", example = "null")
	public String errmsg;

	@Schema(description = "审核 ID", example = "null")
	public String auditId;

	@Schema(description = "公司 ID", example = "1")
	public Long companyId;

	@Schema(description = "关联店铺 ID（缺省 0）", example = "5")
	public Long distributorId;

	@Schema(description = "资源 ID", example = "null")
	public Long resourceId;

	@Schema(description = "过期时间（Unix 秒，可 null）", example = "null")
	public Long expiredAt;

	@Schema(description = "国家", example = "null")
	public String country;

	@Schema(description = "城市", example = "null")
	public String city;

	@Schema(description = "是否境内（null → 1）", example = "1")
	public Integer isDomestic;

	@Schema(description = "是否直营（null → 1）", example = "1")
	public Integer isDirectStore;

	@Schema(description = "是否营业（null/true → 1，false → 0）", example = "1")
	public Integer isOpen;

	@Schema(description = "是否默认店（null → false，Boolean）", example = "false")
	public Boolean isDefault;

	@Schema(description = "创建时间（Unix 秒）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "null")
	public Integer updated;

	@Schema(description = "图片（DB JSON 解析；空白/非法 → null）", example = "null")
	public Object picList;

	@Schema(description = "是否有效（expired_at null/≥now → true）", example = "true")
	public Boolean is_valid;
}

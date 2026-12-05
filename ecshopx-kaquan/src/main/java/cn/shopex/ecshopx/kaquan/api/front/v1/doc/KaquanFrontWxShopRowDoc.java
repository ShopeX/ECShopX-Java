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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；微信门店行（{@code WxShopsListForUserDiscountService.toShopEntry} 29 键，camelCase 混合）。
 * companyName/storeName null → ""；picList 库 JSON 数组解析（空白/非法 → []）；
 * is_valid=expiredAt≥now 布尔；expiredAt null → 0。
 * **companyName 在 wxapp_appid 命中微信授权主体名时被主体名覆写**（用户券详情路径）。
 */
@Schema(name = "KaquanFrontWxShopRow", description = "微信门店行 29 键")
public class KaquanFrontWxShopRowDoc {

	@Schema(description = "微信门店 ID", example = "12345", nullable = true)
	public Long wxShopId;

	@Schema(description = "公司名（null → 空串；命中微信主体名时被覆写）", example = "某某公司")
	public String companyName;

	@Schema(description = "门店名（null → 空串）", example = "某某门店")
	public String storeName;

	@ArraySchema(arraySchema = @Schema(description = "门店图片列表（库 JSON 解析；空白/非法 → []）"))
	public List<Object> picList;

	@Schema(description = "是否有效（expiredAt ≥ now）", example = "true")
	public Boolean is_valid;

	@Schema(description = "授权过期时间（epoch 秒；null → 0）", example = "1783526400")
	public Long expiredAt;

	@Schema(description = "经度", nullable = true)
	public String lng;

	@Schema(description = "纬度", nullable = true)
	public String lat;

	@Schema(description = "门店地址", nullable = true)
	public String address;

	@Schema(description = "联系电话", nullable = true)
	public String contractPhone;

	@Schema(description = "营业时间", nullable = true)
	public String hour;

	@Schema(description = "地图 POI ID", nullable = true)
	public String mapPoiId;

	@Schema(description = "微信 POI ID", nullable = true)
	public String poiId;

	@Schema(description = "门店类目", nullable = true)
	public String category;

	@Schema(description = "归属店铺 ID（缺省 0）", example = "0", nullable = true)
	public Long distributorId;

	@Schema(description = "添加方式（缺省 3）", example = "3", nullable = true)
	public Integer addType;

	@Schema(description = "微信门店审核状态（缺省 5）", example = "5", nullable = true)
	public Integer status;

	@Schema(description = "审核错误信息", nullable = true)
	public String errmsg;

	@Schema(description = "公司 ID", example = "38", nullable = true)
	public Long companyId;

	@Schema(description = "微信审核单 ID", nullable = true)
	public String auditId;

	@Schema(description = "资源 ID", nullable = true)
	public Long resourceId;

	@Schema(description = "是否默认门店（缺省 false）", example = "false", nullable = true)
	public Boolean isDefault;

	@Schema(description = "国家", nullable = true)
	public String country;

	@Schema(description = "城市", nullable = true)
	public String city;

	@Schema(description = "是否境内（缺省 1）", example = "1", nullable = true)
	public Integer isDomestic;

	@Schema(description = "是否直营（缺省 1）", example = "1", nullable = true)
	public Integer isDirectStore;

	@Schema(description = "是否营业（缺省 true）", example = "true", nullable = true)
	public Boolean isOpen;

	@Schema(description = "创建时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer created;

	@Schema(description = "更新时间（epoch 秒）", example = "1780848000", nullable = true)
	public Integer updated;
}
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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；兑换券核销软失败可选店铺列表行（普通店铺）。
 * 证据：{@code DistributorEasyListQueryService.toEasyRow}——13 个固定键；
 * 由 {@code DiscountCardConsumeSoftFailDistributorListService.buildDistributorPayload} 经 buildEasyList 返回
 * （券面 distributor_id 为空 → is_all 全量列表；非空 → 按 CSV 拆出的 distributorIds 过滤）。
 */
@Schema(name = "DiscountCardConsumeShopEasyRow", description = "可选店铺行（普通店铺，toEasyRow 13 固定键）")
public class DiscountCardConsumeShopEasyRowDoc {

	@Schema(description = "店铺地址（null → 空串）", example = "某某路1号")
	public String address;

	@Schema(description = "店铺名称（null → 空串）", example = "旗舰店")
	public String name;

	@Schema(description = "店铺编码（null → 空串）", example = "S001")
	public String shop_code;

	@Schema(description = "手机号（null → 空串）", example = "13800000000")
	public String mobile;

	@Schema(description = "联系人（null → 空串）", example = "张三")
	public String contact;

	@Schema(description = "店铺 ID（null → 0）", example = "1")
	public Long distributor_id;

	@Schema(description = "店铺 logo（可为 null）", example = "https://cdn.example.com/logo.png")
	public String logo;

	@Schema(description = "营业时间（null → 空串）", example = "09:00-18:00")
	public String hour;

	@Schema(description = "父店铺 ID（shop_id，null → 0）", example = "0")
	public Long parent_distributor_id;

	@Schema(description = "经度（null → 空串）", example = "121.47")
	public String lng;

	@Schema(description = "纬度（null → 空串）", example = "31.23")
	public String lat;

	@Schema(description = "是否分销商（null 视为 true）", example = "true")
	public Boolean is_distributor;

	@Schema(description = "是否默认店铺（is_default != 0）", example = "false")
	public Boolean is_default;
}
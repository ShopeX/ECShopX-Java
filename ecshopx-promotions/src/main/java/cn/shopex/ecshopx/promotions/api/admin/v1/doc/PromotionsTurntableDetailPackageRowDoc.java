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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；大转盘详情 coupons 奖项的券包行（CardPackageRowMapperService.toSnakeCaseMap:27-39，恒 9 键）。
 * 类型证据 CardPackage 域。
 */
@Schema(name = "PromotionsTurntableDetailPackageRow")
public class PromotionsTurntableDetailPackageRowDoc {

	@Schema(description = "券包 ID", example = "1")
	public Long package_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "券包标题", example = "新人券包")
	public String title;

	@Schema(description = "券包描述", example = "")
	public String package_describe;

	@Schema(description = "限领次数（可 null）", example = "1")
	public Integer limit_count;

	@Schema(description = "领取数（缺省 0）", example = "0")
	public Integer get_num;

	@Schema(description = "行状态（缺省 1）", example = "1")
	public Integer row_status;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒，可 null）", example = "1764806400")
	public Integer updated;

}

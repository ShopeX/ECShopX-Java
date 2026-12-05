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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；用户白名单店铺列表成功信封（标准 ApiResult；data 直接为数组）。
 * 行 = 原始 toApiRow 73 键（DistributionRawDistributorInfoRow 同构复用；**未格式化未解密**：mobile/contact 加密原样、rate Integer、is_* 未归一）。
 * 判定：会员存储手机号（加密值）匹配白名单 → 有效店铺（is_valid=1/true）distributor_id ASC；无手机号/无白名单/无有效店铺 → []。
 */
@Schema(name = "DistributionWhitelistShopsSuccessEnvelope")
public class DistributionWhitelistShopsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "原始店铺行数组（73 键；无命中 []）")
	@ArraySchema(schema = @Schema(implementation = DistributionRawDistributorInfoRowDoc.class))
	public List<Object> data;
}

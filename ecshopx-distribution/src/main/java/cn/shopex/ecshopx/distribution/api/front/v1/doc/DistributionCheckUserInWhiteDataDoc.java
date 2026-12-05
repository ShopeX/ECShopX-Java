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
 * 仅 OpenAPI 文档；白名单校验 data（恒 1 键 status Boolean，Map.of）。判定：店铺行不存在（**仅按 distributor_id 查，无 company 过滤**）→ false；open_divided null/0 → true（未开启分账无需白名单）；否则会员存储手机号（members.mobile 加密值原样）匹配 distributor_white_list（distributor_id+mobile）命中 → true。
 */
@Schema(name = "DistributionCheckUserInWhiteData")
public class DistributionCheckUserInWhiteDataDoc {

	@Schema(description = "是否可访问（未开分账恒 true；开启后须手机号在白名单）", example = "true")
	public Boolean status;
}

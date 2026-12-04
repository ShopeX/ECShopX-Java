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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；申请字段成功信封（标准 ApiResult；**data 直接为字段数组**）。
 * prevention Redis 缓存（TTL；未持锁轮询 30×50ms 仍无 → []）；语言=RequestLangTag（Accept-Language）。只读（缓存写入为副作用）。
 */
@Schema(name = "CommunityApplyFieldsSuccessEnvelope")
public class CommunityApplyFieldsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "字段数组（见 CommunityApplyFieldsRow；无配置/缓存未命中 → []）")
	public java.util.List<CommunityApplyFieldsRowDoc> data;
}

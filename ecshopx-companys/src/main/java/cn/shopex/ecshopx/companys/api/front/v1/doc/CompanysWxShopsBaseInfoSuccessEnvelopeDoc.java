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
 * 仅 OpenAPI 文档；站点基本信息成功响应（**非标准 ApiResult：仅 {data:...}**）。类级 @FrontNoAuth（security=[]）。只读（协议 Redis 缺失时 DB 回填缓存为副作用）。
 */
@Schema(name = "CompanysWxShopsBaseInfoSuccessEnvelope")
public class CompanysWxShopsBaseInfoSuccessEnvelopeDoc {

	@Schema(description = "基本信息（切片条件键 + protocol）")
	public CompanysWxShopsBaseInfoDataDoc data;
}

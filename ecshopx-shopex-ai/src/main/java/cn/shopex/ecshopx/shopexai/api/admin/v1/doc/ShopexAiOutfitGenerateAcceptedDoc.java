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


package cn.shopex.ecshopx.shopexai.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；穿搭生成受理响应（**shopexai.outfit.use-queue=true（默认）分支**；**无 ApiResult 包装**）。
 * request_id=UUID（穿搭日志 request_id，同为结果缓存键）。
 * 副作用：INSERT member_outfit_log（回读失败 → 真实 400「穿搭日志写入失败」）+ Redis 写 pending 状态
 * {status:"pending",created_at,job_completed:false}（TTL 3600s）+ **ASYNC Redis slow 队列
 * job:89:ShopexAIBundle\\Jobs\\GenerateOutfitJob**（重试 2 次间隔 3s；payload：person_image_url/top_garment_url/
 * bottom_garment_url/cache_key/cache_ttl/company_id=1/operator_id=1/distributor_id=0）。结果经缓存键查询。
 */
@Schema(name = "ShopexAiOutfitGenerateAccepted")
public class ShopexAiOutfitGenerateAcceptedDoc {

	@Schema(description = "请求ID（UUID；结果缓存键）", example = "3f2b8c1e-9d4a-4b7e-8c2f-1a5d6e7f8a9b")
	public String request_id;
}

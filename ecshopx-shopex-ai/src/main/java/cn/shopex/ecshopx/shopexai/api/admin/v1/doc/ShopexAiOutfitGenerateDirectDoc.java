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
 * 仅 OpenAPI 文档；穿搭生成直连响应（**shopexai.outfit.use-queue=false 分支**；无 ApiResult 包装）。
 * 同步 POST 远端 shopexai.outfit.remote-url（person_image_url/top_garment_url/bottom_garment_url），
 * 远端响应整包透传写结果缓存（附加 job_completed=true/completed_at）；**远端异常被捕获**：缓存写
 * {job_completed:true,error:true,person_image_url,top_garment_url,bottom_garment_url}，响应 completed=false（仍 HTTP 200）。
 * 副作用：INSERT member_outfit_log + 结果缓存（TTL 3600s）。
 */
@Schema(name = "ShopexAiOutfitGenerateDirect")
public class ShopexAiOutfitGenerateDirectDoc {

	@Schema(description = "请求ID（UUID；结果缓存键）", example = "3f2b8c1e-9d4a-4b7e-8c2f-1a5d6e7f8a9b")
	public String request_id;

	@Schema(description = "生成是否成功（远端成功 true；远端异常 false（错误详情在结果缓存））", example = "true")
	public Boolean completed;
}

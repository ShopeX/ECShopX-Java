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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广码日志请求体（popularize front PromoterController.logPromoterQrcode，
 * {@code @FlexibleBody(required = false) Map}）。
 *
 * <p>证据：控制器把 {@code toObjectMap(request)} 与 body 合并成 inputData 后
 * **只做一行 {@code log.debug("推荐关系跟踪 inputData：{}", inputData)}**，
 * **不读取任何具体键、不做校验、不写库**。因此本端点**没有固定业务字段**：
 * 任意 JSON 对象 / query 参数 / form 字段都被整体接受并落到 DEBUG 日志。
 *
 * <p>下列键仅为**调用样例**（与同 bundle 推广码 scene 参数同名，便于前端对齐），
 * **不是契约必填项，服务端也不解析**；未列出的键同样被接受。
 */
@Schema(
		name = "PopularizeFrontQrcodeLogBody",
		description =
				"推广码跟踪日志请求体：**任意键值对象**（服务端仅整体写 DEBUG 日志，不解析具体键、不校验、不写库）。"
						+ "样例 {\"uid\":\"102\",\"dtid\":\"5\",\"qr\":\"1\"}；同名 body 覆盖 query")
public class PopularizeFrontQrcodeLogBodyDoc {

	@Schema(description = "样例键（非契约）：推广人标识，与推广码 scene 的 uid 对齐；服务端不解析", example = "102")
	public Object uid;

	@Schema(description = "样例键（非契约）：门店 ID，与推广码 scene 的 id 对齐；服务端不解析", example = "5")
	public Object dtid;

	@Schema(description = "样例键（非契约）：门店码标识，与推广码 scene 的 qr 对齐；服务端不解析", example = "1")
	public Object qr;
}
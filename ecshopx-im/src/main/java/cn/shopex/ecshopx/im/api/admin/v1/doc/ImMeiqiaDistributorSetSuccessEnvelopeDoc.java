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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置店铺美洽客服配置成功信封（标准 ApiResult，im admin ImController.setDistributorMeiQia）。
 * 证据：{@code MeiqiaConfigService.saveDistributorMeiQia} 写 Redis 后返回 getDistributorMeiQia——
 * 刚写入的配置必然命中解析 → data 为店铺配置 2 键 {channel,meiqia_url}（meiqia_url 固定 6 键补齐；复用 ImMeiqiaDistributorRow）。
 * 副作用：Redis im:meiqia:distributor:{companyId}:{distributor_id 原样} 写入；显式操作员日志（operator_name=设置店铺美洽客服配置，
 * params=合并入参 JSON，ip=X-Forwarded-For 首值/remoteAddr；日志异常忽略不影响响应）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "ImMeiqiaDistributorSetSuccessEnvelope")
public class ImMeiqiaDistributorSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存后店铺配置（channel/meiqia_url 2 键）")
	public ImMeiqiaDistributorGetSuccessEnvelopeDoc.ImMeiqiaDistributorRowDoc data;
}
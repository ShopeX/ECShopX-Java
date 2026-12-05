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
 * 仅 OpenAPI 文档；分销商详情 data 的 config 补充部分（与 DistributionFrontStoreRow allOf 合并表达平铺 80 键；本类仅含 config 键，非独立嵌套对象）。店铺解析：默认店（is_default=1；无效/非自营需切总店）→ 总店（distributor_id 覆写 0）→ 均无 → **仅 {config} 1 键**。config：distribution_basic_config 命中 11 键 / 无行 []。
 */
@Schema(name = "DistributionDistributorDetailData")
public class DistributionDistributorDetailDataDoc {

	@Schema(description = "分销基础配置（命中 11 键对象 / 无行 []）", oneOf = {DistributionBasicConfigDataDoc.class, java.util.List.class})
	public Object config;
}

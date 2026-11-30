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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;

/** 仅 OpenAPI 文档；店铺详情 offline_aftersales_address 的空数组形态（无线下售后地址时 {@code List.of()}）。 */
@Schema(name = "DistributionDistributorInfoEmptyArray", description = "空数组 []")
public class DistributionDistributorInfoEmptyArrayDoc extends ArrayList<Object> {

	private static final long serialVersionUID = 1L;
}